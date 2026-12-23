package com.example.shopcore.order.service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.example.shopcore.cart.event.CheckoutCartCleanupEvent;
import com.example.shopcore.cart.model.Cart;
import com.example.shopcore.cart.model.CartItem;
import com.example.shopcore.cart.repository.CartItemRepository;
import com.example.shopcore.cart.repository.CartRepository;
import com.example.shopcore.catalog.entity.Product;
import com.example.shopcore.catalog.event.ProductChangedEvent;
import com.example.shopcore.catalog.repository.ProductRepository;
import com.example.shopcore.common.api.PageResponse;
import com.example.shopcore.common.exception.AppException;
import com.example.shopcore.common.exception.ErrorCode;
import com.example.shopcore.notification.enums.NotificationType;
import com.example.shopcore.notification.service.NotificationService;
import com.example.shopcore.order.dto.request.CheckoutRequest;
import com.example.shopcore.order.dto.response.CheckoutResponse;
import com.example.shopcore.order.dto.response.OrderDetailResponse;
import com.example.shopcore.order.dto.response.OrderItemResponse;
import com.example.shopcore.order.dto.response.OrderSummaryResponse;
import com.example.shopcore.order.entity.CancelledOrderItem;
import com.example.shopcore.order.entity.CheckoutKey;
import com.example.shopcore.order.entity.Order;
import com.example.shopcore.order.entity.OrderItem;
import com.example.shopcore.order.entity.OutboxEvent;
import com.example.shopcore.order.enums.OutboxEventType;
import com.example.shopcore.order.enums.OutboxStatus;
import com.example.shopcore.order.enums.OrderStatus;
import com.example.shopcore.order.enums.PaymentMethod;
import com.example.shopcore.order.enums.PaymentStatus;
import com.example.shopcore.order.repository.CancelledOrderItemRepository;
import com.example.shopcore.order.repository.CheckoutKeyRepository;
import com.example.shopcore.order.repository.OrderItemRepository;
import com.example.shopcore.order.repository.OrderRepository;
import com.example.shopcore.order.repository.OutboxEventRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CheckoutKeyRepository checkoutKeyRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final CancelledOrderItemRepository cancelledOrderItemRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final ObjectMapper objectMapper;
    private final NotificationService notificationService;
    private final OutboxEventRepository outboxEventRepository;

    @Transactional(readOnly = true)
    public PageResponse<OrderSummaryResponse> listUserOrders(OrderStatus status, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new AppException(ErrorCode.BAD_REQUEST);
        }

        UUID userId = UUID.fromString(
                SecurityContextHolder.getContext().getAuthentication().getName());

        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt", "id");
        PageRequest pageRequest = PageRequest.of(page, size, sort);

        Page<Order> orders;
        if (status == null) {
            orders = orderRepository.findAllByUserId(userId, pageRequest);
        } else {
            orders = orderRepository.findAllByUserIdAndStatus(userId, status, pageRequest);
        }

        return buildOrderSummaryPageResponse(orders);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderSummaryResponse> listAdminOrders(OrderStatus status, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new AppException(ErrorCode.BAD_REQUEST);
        }

        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt", "id");
        PageRequest pageRequest = PageRequest.of(page, size, sort);
        if (status == null) {
            return buildOrderSummaryPageResponse(orderRepository.findAll(pageRequest));
        }
        return buildOrderSummaryPageResponse(orderRepository.findAllByStatus(status, pageRequest));
    }

    private PageResponse<OrderSummaryResponse> buildOrderSummaryPageResponse(Page<Order> orders) {
        List<OrderSummaryResponse> orderSummaryResponses = orders.stream()
                .map(order -> buildOrderSummaryResponse(order))
                .toList();

        return PageResponse.<OrderSummaryResponse>builder()
                .page(orders.getNumber())
                .size(orders.getSize())
                .sort("createdAt,desc")
                .totalPages(orders.getTotalPages())
                .totalElements(orders.getTotalElements())
                .content(orderSummaryResponses)
                .build();
    }

    @Transactional(readOnly = true)
    public OrderDetailResponse getUserOrderDetail(UUID orderId) {
        UUID userId = UUID.fromString(SecurityContextHolder.getContext().getAuthentication().getName());
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));
        return loadOrderDetailResponse(order);
    }

    @Transactional(readOnly = true)
    public OrderDetailResponse getAdminOrderDetail(UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));
        return loadOrderDetailResponse(order);
    }

    @Transactional
    public OrderDetailResponse updateAdminOrderStatus(UUID orderId, OrderStatus status) {
        Order order = orderRepository.findOrderByIdWithWriteLock(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));
        applyAdminOrderStatus(order, status);
        Order savedOrder = orderRepository.save(order);
        return loadOrderDetailResponse(savedOrder);
    }

    private OrderDetailResponse loadOrderDetailResponse(Order order) {
        // The Cancelled Orders tab uses the same detail API. Read its items from the cancelled items table.
        if (order.getStatus() == OrderStatus.CANCELLED) {
            return buildCancelledOrderDetailResponse(order);
        }
        List<OrderItemResponse> orderItemResponses = order.getOrderItems().stream()
                .map(orderItem -> buildOrderItemResponse(orderItem))
                .toList();
        return buildOrderDetailResponse(order, orderItemResponses);
    }

    private OrderSummaryResponse buildOrderSummaryResponse(Order order) {
        return OrderSummaryResponse.builder()
                .orderId(order.getId())
                .status(order.getStatus())
                .paymentMethod(order.getPaymentMethod())
                .paymentStatus(order.getPaymentStatus())
                .totalVnd(order.getTotalVnd())
                .createdAt(order.getCreatedAt())
                .build();
    }

    private OrderDetailResponse buildOrderDetailResponse(Order order, List<OrderItemResponse> orderItemResponses) {
        return OrderDetailResponse.builder()
                .orderId(order.getId())
                .status(order.getStatus())
                .paymentMethod(order.getPaymentMethod())
                .paymentStatus(order.getPaymentStatus())
                .totalVnd(order.getTotalVnd())
                .createdAt(order.getCreatedAt())
                .recipientName(order.getRecipientName())
                .phone(order.getPhone())
                .addressLine(order.getAddressLine())
                .items(orderItemResponses)
                .build();
    }

    private OrderItemResponse buildOrderItemResponse(OrderItem orderItem) {
        return OrderItemResponse.builder()
                .productId(orderItem.getProduct().getId())
                .skuSnapshot(orderItem.getSkuSnapshot())
                .nameSnapshot(orderItem.getNameSnapshot())
                .unitPriceSnapshotVnd(orderItem.getUnitPriceSnapshotVnd())
                .quantity(orderItem.getQuantity())
                .build();
    }

    // Create an order for the selected items or return the order from an earlier attempt.
    @Transactional
    public CheckoutResponse checkout(String idempotencyKey, CheckoutRequest checkoutRequest) {
        //check valid IdempotencyKey
        if (idempotencyKey == null || idempotencyKey.isBlank() || idempotencyKey.length() > 128) {
            throw new AppException(ErrorCode.BAD_REQUEST);
        }

        //Normalize cartItemIds
        UUID userId = UUID.fromString(SecurityContextHolder.getContext().getAuthentication().getName());
        List<UUID> cartItemIds = checkoutRequest.getCartItemIds().stream().sorted((a, b) -> a.compareTo(b)).toList();
        List<Object> checkoutIntent = buildCheckoutIntent(cartItemIds, checkoutRequest);
        byte[] intentHash = calculateCheckoutIntentHash(checkoutIntent);
        Optional<CheckoutKey> checkoutKey = checkoutKeyRepository.findByUserIdAndIdempotencyKey(userId, idempotencyKey);
        if (checkoutKey.isPresent()) {
            return getExistingCheckoutResponse(checkoutKey.get(), intentHash, userId);
        }

        //find cartItems belong to this user
        Cart cart = cartRepository.findCartWithWriteLockByUserId(userId)
                .orElseThrow(() -> new AppException(ErrorCode.EMPTY_CART));

        // Another checkout may have saved this key while we waited for the cart lock.
        checkoutKey = checkoutKeyRepository.findByUserIdAndIdempotencyKey(userId, idempotencyKey);
        if (checkoutKey.isPresent()) {
            return getExistingCheckoutResponse(checkoutKey.get(), intentHash, userId);
        }

        if (!cart.getVersion().equals(checkoutRequest.getCartVersion())) {
            throw new AppException(ErrorCode.CART_CHANGED);
        }

        List<CartItem> cartItems = cartItemRepository.findAllByCart_IdAndIdIn(cart.getId(), cartItemIds);
        if (cartItems.size() != cartItemIds.size()) {
            if (cartItems.isEmpty() && !cartItemRepository.existsByCart_Id(cart.getId())) {
                throw new AppException(ErrorCode.EMPTY_CART);
            }
            throw new AppException(ErrorCode.NOT_FOUND);
        }

        //Add item to orderItems
        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cartItems) {
            Product product = productRepository.findByIdAndActiveTrue(cartItem.getProductId())
                    .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
            if (product.getStock() < cartItem.getQuantity()) {
                throw new AppException(ErrorCode.STOCK_INSUFFICIENT);
            }
            OrderItem orderItem = OrderItem.builder()
                    .product(product)
                    .skuSnapshot(product.getSku())
                    .nameSnapshot(product.getName())
                    .unitPriceSnapshotVnd(product.getPriceVnd())
                    .quantity(cartItem.getQuantity())
                    .build();
            orderItems.add(orderItem);
            product.setStock(product.getStock() - cartItem.getQuantity());
            productRepository.save(product);
            eventPublisher.publishEvent(new ProductChangedEvent(product.getId()));
        }
        //Total vnd
        Long totalVnd = calculateTotalVnd(orderItems);

        //Build order
        Order order = Order.builder()
                .userId(userId)
                .status(OrderStatus.PENDING)
                .paymentMethod(checkoutRequest.getPaymentMethod())
                .paymentStatus(PaymentStatus.UNPAID)
                .totalVnd(totalVnd)
                .recipientName(checkoutRequest.getRecipientName().trim())
                .phone(checkoutRequest.getPhone().trim())
                .addressLine(checkoutRequest.getAddressLine().trim())
                .build();

        order = orderRepository.save(order);

        // Keep both sides in sync so cart cleanup can read the purchased items.
        for (OrderItem orderItem : orderItems) {
            orderItem.setOrder(order);
            order.getOrderItems().add(orderItem);
        }
        orderItemRepository.saveAll(orderItems);

        //Save New CheckOutKey
        CheckoutKey newCheckoutKey = CheckoutKey.builder()
                .userId(userId)
                .idempotencyKey(idempotencyKey)
                .intentHash(intentHash)
                .orderId(order.getId())
                .build();
        checkoutKeyRepository.save(newCheckoutKey);
        saveOrderOutboxEvent(order.getId(), userId, OutboxEventType.ORDER_CREATED);
        notificationService.saveOrderNotification(userId, order.getId(), NotificationType.ORDER_CREATED);

        //Publish  Clean Cart Event Before CheckOut Commit Transaction
        CheckoutCartCleanupEvent checkoutCartCleanupEvent = CheckoutCartCleanupEvent.builder()
                .orderId(order.getId())
                .build();
        eventPublisher.publishEvent(checkoutCartCleanupEvent);

        return CheckoutResponse.builder()
                .orderId(order.getId())
                .status(order.getStatus())
                .paymentMethod(order.getPaymentMethod())
                .paymentStatus(order.getPaymentStatus())
                .totalVnd(order.getTotalVnd())
                .build();
    }

    // Return the old order when the user retries the same checkout.
    private CheckoutResponse getExistingCheckoutResponse(CheckoutKey checkoutKey, byte[] intentHash, UUID userId) {
        if (!Arrays.equals(checkoutKey.getIntentHash(), intentHash)) {
            throw new AppException(ErrorCode.IDEMPOTENCY_CONFLICT);
        }
        Order order = orderRepository.findByIdAndUserId(checkoutKey.getOrderId(), userId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));
        return CheckoutResponse.builder()
                .orderId(order.getId())
                .status(order.getStatus())
                .paymentMethod(order.getPaymentMethod())
                .paymentStatus(order.getPaymentStatus())
                .totalVnd(order.getTotalVnd())
                .build();
    }

    // Gather the details that define the user's checkout, including the selected items.
    public List<Object> buildCheckoutIntent(List<UUID> selectedCartItemIds, CheckoutRequest checkoutRequest) {
        return List.of(
                selectedCartItemIds,
                checkoutRequest.getCartVersion(),
                checkoutRequest.getRecipientName().trim(),
                checkoutRequest.getPhone().trim(),
                checkoutRequest.getAddressLine().trim(),
                checkoutRequest.getPaymentMethod().name()
        );
    }

    // Give checkout retries a fingerprint so we can tell whether the request changed.
    public byte[] calculateCheckoutIntentHash(List<Object> checkoutIntent) {
        try {
            byte[] checkoutJsonBytes = objectMapper.writeValueAsBytes(checkoutIntent);
            return MessageDigest.getInstance("SHA-256").digest(checkoutJsonBytes);
        } catch (JsonProcessingException | NoSuchAlgorithmException exception) {
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }


    private long calculateTotalVnd(List<OrderItem> orderItems) {
        long totalVnd = 0L;
        try {
            for (OrderItem orderItem : orderItems) {
                long lineTotal = Math.multiplyExact(orderItem.getUnitPriceSnapshotVnd(),
                        (long) orderItem.getQuantity());
                totalVnd = Math.addExact(totalVnd, lineTotal);
            }
        } catch (ArithmeticException exception) {
            throw new AppException(ErrorCode.BAD_REQUEST);
        }
        return totalVnd;
    }

    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    public void removePurchasedCartItems(CheckoutCartCleanupEvent checkoutCartCleanupEvent) {
        UUID userId = UUID.fromString(SecurityContextHolder.getContext().getAuthentication().getName());
        Order order = orderRepository.findById(checkoutCartCleanupEvent.getOrderId()).orElseThrow(
                () -> new AppException(ErrorCode.ORDER_NOT_FOUND)
        );
        List<OrderItem> orderItems = order.getOrderItems();
        List<UUID> productIds = orderItems.stream().map(orderItem -> orderItem.getProduct().getId()).toList();
        Cart cart = cartRepository.findByUserId(userId).orElseThrow(
                () -> new AppException(ErrorCode.CART_NOT_FOUND)
        );
        List<CartItem> purchasedItems = cartItemRepository.findAllByCart_IdAndProductIdIn(cart.getId(), productIds);
        cartItemRepository.deleteAll(purchasedItems);

    }
    @Transactional
    public OrderDetailResponse cancelUserOrder(UUID orderId) {
        UUID userId = UUID.fromString(SecurityContextHolder.getContext().getAuthentication().getName());
        // Lock the order so another cancel request waits for this one to finish.
        Order order = orderRepository.findOrderByIdAndUserIdWithWriteLock(orderId, userId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        // Return the cancelled order without restoring stock again.
        if (order.getStatus() == OrderStatus.CANCELLED) {
            return buildCancelledOrderDetailResponse(order);
        }
        if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.CONFIRMED) {
            throw new AppException(ErrorCode.ORDER_NOT_CANCELLABLE);
        }

        List<OrderItem> orderItems = orderItemRepository.findAllByOrder_Id(orderId);
        List<CancelledOrderItem> cancelledOrderItems = orderItems.stream()
                .map(orderItem -> buildCancelledOrderItem(orderId, orderItem))
                .toList();

        for (OrderItem orderItem : orderItems) {
            Product product = orderItem.getProduct();
            long newStock = (long) product.getStock() + orderItem.getQuantity();
            if (newStock > Integer.MAX_VALUE) {
                throw new AppException(ErrorCode.CONFLICT);
            }

            product.setStock((int) newStock);
            productRepository.save(product);
            eventPublisher.publishEvent(new ProductChangedEvent(product.getId()));
        }

        cancelledOrderItemRepository.saveAll(cancelledOrderItems);
        orderItemRepository.deleteAll(orderItems);
        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
        saveOrderOutboxEvent(orderId, userId, OutboxEventType.ORDER_CANCELLED);
        notificationService.saveOrderNotification(userId, orderId, NotificationType.ORDER_CANCELLED);
        return buildCancelledOrderDetailResponse(order);
    }

    public void saveOrderOutboxEvent(UUID orderId, UUID userId, OutboxEventType eventType) {
        UUID eventId = UUID.randomUUID();
        Instant occurredAt = Instant.now();
        Map<String, String> payload = Map.of(
                "eventId", eventId.toString(),
                "orderId", orderId.toString(),
                "userId", userId.toString(),
                "eventType", eventType.name(),
                "occurredAt", occurredAt.toString()
        );

        OutboxEvent outboxEvent = OutboxEvent.builder()
                .id(eventId)
                .orderId(orderId)
                .userId(userId)
                .eventType(eventType)
                .payload(payload)
                .status(OutboxStatus.PENDING)
                .attemptCount(0)
                .build();
        outboxEventRepository.save(outboxEvent);
    }

    private void applyAdminOrderStatus(Order order, OrderStatus nextStatus) {
        OrderStatus[] orderStatuses = {
                OrderStatus.PENDING,
                OrderStatus.CONFIRMED,
                OrderStatus.SHIPPED,
                OrderStatus.DELIVERED
        };
        List<OrderStatus> statusSequence = Arrays.asList(orderStatuses);
        int currentIndex = statusSequence.indexOf(order.getStatus());
        int nextIndex = statusSequence.indexOf(nextStatus);

        if (currentIndex < 0 || nextIndex < 0 || nextIndex - currentIndex != 1) {
            throw new AppException(ErrorCode.CONFLICT);
        }

        order.setStatus(nextStatus);
        if (nextStatus == OrderStatus.DELIVERED && order.getPaymentMethod() == PaymentMethod.COD) {
            order.setPaymentStatus(PaymentStatus.PAID);
        }
    }

    private OrderDetailResponse buildCancelledOrderDetailResponse(Order order) {
        List<OrderItemResponse> items = cancelledOrderItemRepository.findAllBySourceOrderId(order.getId())
                .stream()
                .map(item -> OrderItemResponse.builder()
                        .productId(item.getProductId())
                        .skuSnapshot(item.getSkuSnapshot())
                        .nameSnapshot(item.getNameSnapshot())
                        .unitPriceSnapshotVnd(item.getUnitPriceSnapshotVnd())
                        .quantity(item.getQuantity())
                        .build())
                .toList();
        return buildOrderDetailResponse(order, items);
    }

    private CancelledOrderItem buildCancelledOrderItem(UUID orderId, OrderItem orderItem) {
        return CancelledOrderItem.builder()
                .sourceOrderId(orderId)
                .productId(orderItem.getProduct().getId())
                .skuSnapshot(orderItem.getSkuSnapshot())
                .nameSnapshot(orderItem.getNameSnapshot())
                .unitPriceSnapshotVnd(orderItem.getUnitPriceSnapshotVnd())
                .quantity(orderItem.getQuantity())
                .build();
    }
}
