package com.example.shopcore.catalog.repository;

import com.example.shopcore.catalog.entity.Category;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest(showSql = false)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Testcontainers
class CategoryRepositoryTest {

    @Container
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17.12-alpine");

    @DynamicPropertySource
    static void configurePostgres(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.autoconfigure.exclude", () -> "");
        registry.add("spring.flyway.enabled", () -> true);
    }

    @Autowired
    private CategoryRepository categories;

    @Test
    void activeListSkipsInactiveCategoriesAndSortsByName() {
        categories.save(category("Keyboards", true));
        categories.save(category("Archived", false));
        categories.save(category("Displays", true));

        assertThat(categories.findAllByActiveTrueOrderByNameAscIdAsc())
                .extracting(category -> category.getName())
                .containsExactly("Displays", "Keyboards");
    }

    @Test
    void databaseRejectsDuplicateNormalizedNames() {
        categories.save(category("Keyboards", true));
        // Flush here to make PostgreSQL check the unique index inside the assertion.
        assertThatThrownBy(() -> categories.saveAndFlush(category(" keyboards ", true)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private Category category(String name, boolean active) {
        Category category = new Category();
        category.setName(name);
        category.setActive(active);
        return category;
    }
}
