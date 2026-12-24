package com.example.shopcore;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
@Testcontainers
class ShopcoreIntegrationTest {

    private static final String JWT_SECRET = createSigningKey();

    @Container
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17.12-alpine");

    @Container
    static final GenericContainer<?> redis = new GenericContainer<>("redis:7.4.12-alpine")
            .withExposedPorts(6379);

    @Container
    static final KafkaContainer kafka = new KafkaContainer("apache/kafka:4.2.2");

    @DynamicPropertySource
    static void configureTestServices(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("redis.host", redis::getHost);
        registry.add("redis.port", redis::getFirstMappedPort);
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
        registry.add("SHOPCORE_JWT_SECRET", () -> JWT_SECRET);
        registry.add("SHOPCORE_MEDIA_S3_BUCKET", () -> "shopcore-test-media");
        registry.add("AWS_REGION", () -> "ap-south-1");
    }


    @Autowired
    private TestRestTemplate client;

    @Autowired
    private JdbcTemplate jdbc;

    private static String createSigningKey() {
        byte[] key = new byte[32];
        new SecureRandom().nextBytes(key);
        return Base64.getEncoder().encodeToString(key);
    }

    @Test
    void healthReturnsUp() {
        var response = client.getForEntity("/actuator/health", JsonNode.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().path("status").asText()).isEqualTo("UP");
    }

    @Test
    void infoEndpointIsNotExposed() {
        var response = client.getForEntity("/actuator/info", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void productListFiltersByCategoryAndName() {
        UUID firstCategory = UUID.randomUUID();
        UUID secondCategory = UUID.randomUUID();
        String name = "FilterItem" + UUID.randomUUID().toString().replace("-", "");
        jdbc.update("insert into categories (id, name) values (?, ?)", firstCategory, "First " + firstCategory);
        jdbc.update("insert into categories (id, name) values (?, ?)", secondCategory, "Second " + secondCategory);
        jdbc.update("insert into products (id, category_id, sku, name, price_vnd, stock, active) values (?, ?, ?, ?, ?, ?, ?)",
                UUID.randomUUID(), firstCategory, "SKU-" + UUID.randomUUID(), name + " A", 1000, 2, true);
        jdbc.update("insert into products (id, category_id, sku, name, price_vnd, stock, active) values (?, ?, ?, ?, ?, ?, ?)",
                UUID.randomUUID(), secondCategory, "SKU-" + UUID.randomUUID(), name + " B", 1000, 2, true);
        jdbc.update("insert into products (id, category_id, sku, name, price_vnd, stock, active) values (?, ?, ?, ?, ?, ?, ?)",
                UUID.randomUUID(), firstCategory, "SKU-" + UUID.randomUUID(), name + " Hidden", 1000, 2, false);

        var filtered = client.getForEntity("/api/v1/products?name=" + name + "&categoryId=" + firstCategory
                + "&page=0&size=1", JsonNode.class);

        assertThat(filtered.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(filtered.getBody().at("/data/totalElements").asInt()).isEqualTo(1);
        assertThat(filtered.getBody().at("/data/content/0/categoryId").asText())
                .isEqualTo(firstCategory.toString());

        var byCategory = client.getForEntity("/api/v1/products?categoryId=" + firstCategory
                + "&page=0&size=1", JsonNode.class);
        assertThat(byCategory.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(byCategory.getBody().at("/data/totalElements").asInt()).isEqualTo(1);
    }

    @Test
    void seededUserCanOpenCartButOnlyAdminCanListAdminOrders() {
        assertThat(client.getForEntity("/api/v1/cart", String.class).getStatusCode())
                .isEqualTo(HttpStatus.UNAUTHORIZED);

        HttpEntity<Void> user = login("user@shopcore.test", "user@123");
        assertThat(client.exchange("/api/v1/cart", HttpMethod.GET, user, JsonNode.class).getStatusCode())
                .isEqualTo(HttpStatus.OK);
        assertThat(client.exchange("/api/v1/admin/orders", HttpMethod.GET, user, String.class).getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);

        HttpEntity<Void> admin = login("admin@shopcore.test", "admin@123");
        assertThat(client.exchange("/api/v1/admin/orders", HttpMethod.GET, admin, JsonNode.class).getStatusCode())
                .isEqualTo(HttpStatus.OK);
    }

    @Test
    void checkoutRemovesOnlyPurchasedItemsAndReplayKeepsTheSameOrder() throws InterruptedException {
        UUID categoryId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        UUID unselectedProductId = UUID.randomUUID();
        jdbc.update("insert into categories (id, name) values (?, ?)", categoryId, "Checkout test");
        jdbc.update("""
                insert into products (id, category_id, sku, name, price_vnd, stock)
                values (?, ?, ?, ?, ?, ?)
                """, productId, categoryId, "TEST-CHECKOUT", "Test keyboard", 125_000, 3);

        jdbc.update("""
                insert into products (id, category_id, sku, name, price_vnd, stock)
                values (?, ?, ?, ?, ?, ?)
                """, unselectedProductId, categoryId, "TEST-UNSELECTED", "Test mouse", 30_000, 3);

        HttpHeaders headers = new HttpHeaders();
        headers.addAll(login("user@shopcore.test", "user@123").getHeaders());
        var addItem = client.postForEntity("/api/v1/cart/items",
                new HttpEntity<>(Map.of("productId", productId, "quantity", 2), headers), JsonNode.class);
        assertThat(addItem.getStatusCode()).isEqualTo(HttpStatus.OK);
        String itemId = addItem.getBody().path("data").path("id").asText();

        var addUnselected = client.postForEntity("/api/v1/cart/items",
                new HttpEntity<>(Map.of("productId", unselectedProductId, "quantity", 1), headers), JsonNode.class);
        assertThat(addUnselected.getStatusCode()).isEqualTo(HttpStatus.OK);

        var cart = client.exchange("/api/v1/cart", HttpMethod.GET, new HttpEntity<Void>(headers), JsonNode.class);
        assertThat(cart.getStatusCode()).isEqualTo(HttpStatus.OK);

        headers.set("Idempotency-Key", UUID.randomUUID().toString());
        var request = new HttpEntity<>(Map.of(
                "cartItemIds", List.of(itemId),
                "cartVersion", cart.getBody().path("data").path("version").asLong(),
                "recipientName", "Demo User",
                "phone", "0900000000",
                "addressLine", "Demo address",
                "paymentMethod", "COD"), headers);

        var first = client.postForEntity("/api/v1/orders/checkout", request, JsonNode.class);
        assertThat(first.getStatusCode()).isEqualTo(HttpStatus.OK);
        String orderId = first.getBody().path("data").path("orderId").asText();
        assertThat(orderId).isNotBlank();
        assertThat(first.getBody().path("data").path("totalVnd").asLong()).isEqualTo(250_000);
        assertThat(jdbc.queryForObject("""
                select count(*) from outbox_events
                where order_id = ? and event_type = 'ORDER_CREATED'
                """, Integer.class, UUID.fromString(orderId))).isEqualTo(1);

        var cartAfterCheckout = client.exchange("/api/v1/cart", HttpMethod.GET,
                new HttpEntity<Void>(headers), JsonNode.class);
        assertThat(cartAfterCheckout.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(cartAfterCheckout.getBody().at("/data/items").findValuesAsText("productId"))
                .as("products remaining in the cart after checkout")
                .containsExactly(unselectedProductId.toString());

        var replay = client.postForEntity("/api/v1/orders/checkout", request, JsonNode.class);
        assertThat(replay.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(replay.getBody().path("data").path("orderId").asText()).isEqualTo(orderId);
        assertThat(jdbc.queryForObject("select count(*) from outbox_events where order_id = ?",
                Integer.class, UUID.fromString(orderId))).isEqualTo(1);
        assertThat(jdbc.queryForObject("select stock from products where id = ?", Integer.class, productId))
                .isEqualTo(1);
        waitForOrderNotification(UUID.fromString(orderId), "ORDER_CREATED");
        assertThat(jdbc.queryForObject("select stock from products where id = ?", Integer.class,
                unselectedProductId)).isEqualTo(3);

        var cartAfterReplay = client.exchange("/api/v1/cart", HttpMethod.GET,
                new HttpEntity<Void>(headers), JsonNode.class);
        assertThat(cartAfterReplay.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(cartAfterReplay.getBody().path("data")).isEqualTo(cartAfterCheckout.getBody().path("data"));

        var cancelled = client.postForEntity("/api/v1/orders/" + orderId + "/cancel",
                new HttpEntity<>(headers), JsonNode.class);
        assertThat(cancelled.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(jdbc.queryForObject("""
                select count(*) from outbox_events
                where order_id = ? and event_type = 'ORDER_CANCELLED'
                """, Integer.class, UUID.fromString(orderId))).isEqualTo(1);
        waitForOrderNotification(UUID.fromString(orderId), "ORDER_CANCELLED");

        var cancelledAgain = client.postForEntity("/api/v1/orders/" + orderId + "/cancel",
                new HttpEntity<>(headers), JsonNode.class);
        assertThat(cancelledAgain.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(jdbc.queryForObject("select count(*) from outbox_events where order_id = ?",
                Integer.class, UUID.fromString(orderId))).isEqualTo(2);
    }

    @Test
    void failedCartCleanupRollsBackOrderAndOutboxEvent() {
        UUID categoryId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        String idempotencyKey = UUID.randomUUID().toString();
        String recipientName = "Rollback " + productId;
        int outboxCountBefore = jdbc.queryForObject("select count(*) from outbox_events", Integer.class);
        jdbc.update("insert into categories (id, name) values (?, ?)", categoryId, "Rollback " + categoryId);
        jdbc.update("""
                insert into products (id, category_id, sku, name, price_vnd, stock)
                values (?, ?, ?, ?, ?, ?)
                """, productId, categoryId, "ROLLBACK-" + productId, "Rollback item", 10_000, 3);

        HttpHeaders headers = new HttpHeaders();
        headers.addAll(login("user@shopcore.test", "user@123").getHeaders());
        var added = client.postForEntity("/api/v1/cart/items",
                new HttpEntity<>(Map.of("productId", productId, "quantity", 2), headers), JsonNode.class);
        assertThat(added.getStatusCode()).isEqualTo(HttpStatus.OK);
        String cartItemId = added.getBody().path("data").path("id").asText();
        var cart = client.exchange("/api/v1/cart", HttpMethod.GET, new HttpEntity<Void>(headers), JsonNode.class);
        long cartVersion = cart.getBody().path("data").path("version").asLong();

        jdbc.execute("""
                create function reject_smoke_cart_delete() returns trigger as $$
                begin
                    if old.product_id = '%s'::uuid then
                        raise exception 'forced cart cleanup failure';
                    end if;
                    return old;
                end;
                $$ language plpgsql
                """.formatted(productId));
        jdbc.execute("""
                create trigger reject_smoke_cart_delete_trigger
                before delete on cart_items
                for each row execute function reject_smoke_cart_delete()
                """);

        try {
            headers.set("Idempotency-Key", idempotencyKey);
            var request = new HttpEntity<>(Map.of(
                    "cartItemIds", List.of(cartItemId),
                    "cartVersion", cartVersion,
                    "recipientName", recipientName,
                    "phone", "0900000000",
                    "addressLine", "Demo address",
                    "paymentMethod", "COD"), headers);
            var failed = client.postForEntity("/api/v1/orders/checkout", request, JsonNode.class);
            assertThat(failed.getStatusCode().is5xxServerError()).isTrue();
            assertThat(jdbc.queryForObject("select count(*) from checkout_keys where idem_key = ?",
                    Integer.class, idempotencyKey)).isZero();
            assertThat(jdbc.queryForObject("select count(*) from orders where recipient_name = ?",
                    Integer.class, recipientName)).isZero();
            assertThat(jdbc.queryForObject("select count(*) from outbox_events", Integer.class))
                    .isEqualTo(outboxCountBefore);
            assertThat(jdbc.queryForObject("select stock from products where id = ?", Integer.class,
                    productId)).isEqualTo(3);
        } finally {
            jdbc.execute("drop trigger reject_smoke_cart_delete_trigger on cart_items");
            jdbc.execute("drop function reject_smoke_cart_delete()");
            var removed = client.exchange("/api/v1/cart/items/" + productId, HttpMethod.DELETE,
                    new HttpEntity<Void>(headers), JsonNode.class);
            assertThat(removed.getStatusCode()).isEqualTo(HttpStatus.OK);
        }
    }

    private void waitForOrderNotification(UUID orderId, String type) throws InterruptedException {
        Instant deadline = Instant.now().plus(Duration.ofSeconds(15));
        int count = 0;

        while (Instant.now().isBefore(deadline)) {
            count = jdbc.queryForObject(
                    "select count(*) from notifications where order_id = ? and type = ?",
                    Integer.class, orderId, type);
            if (count == 1) {
                break;
            }
            Thread.sleep(100);
        }

        assertThat(count).as("notification %s for order %s", type, orderId).isEqualTo(1);
    }

    private HttpEntity<Void> login(String email, String password) {
        var response = client.postForEntity("/api/v1/auth/login",
                Map.of("email", email, "password", password), JsonNode.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        String accessToken = response.getBody().path("data").path("accessToken").asText();
        assertThat(accessToken).isNotBlank();
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        return new HttpEntity<>(headers);
    }
}
