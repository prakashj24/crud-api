package com.learning.crudapi.order;

import com.learning.crudapi.common.dto.PageResponse;
import com.learning.crudapi.common.exception.BusinessRuleException;
import com.learning.crudapi.common.exception.ResourceNotFoundException;
import com.learning.crudapi.order.dto.CreateOrderRequest;
import com.learning.crudapi.order.dto.OrderItemRequest;
import com.learning.crudapi.order.dto.OrderResponse;
import com.learning.crudapi.product.Product;
import com.learning.crudapi.product.ProductRepository;
import com.learning.crudapi.user.User;
import com.learning.crudapi.user.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
                        UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    /** Places an order for the authenticated user, atomically reserving stock. */
    @Transactional
    public OrderResponse create(UserDetails principal, CreateOrderRequest request) {
        User user = requireUser(principal.getUsername());
        Order order = new Order(user);

        for (OrderItemRequest line : request.items()) {
            Product product = productRepository.findById(line.productId())
                    .orElseThrow(() -> ResourceNotFoundException.of("Product", line.productId()));

            // Conditional UPDATE: succeeds (1 row) only if enough stock exists, so
            // two concurrent orders can never both decrement past zero.
            int reserved = productRepository.decrementStock(product.getId(), line.quantity());
            if (reserved == 0) {
                throw new BusinessRuleException(
                        "Insufficient stock for '%s' (requested %d, available %d)"
                                .formatted(product.getName(), line.quantity(), product.getStockQuantity()));
            }

            order.addItem(new OrderItem(
                    product.getId(),
                    product.getName(),
                    product.getPrice(),
                    line.quantity()));
        }

        order.recalculateTotal();
        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> findForCaller(UserDetails principal, Pageable pageable) {
        // Step 1: page over IDs only.
        Page<Long> idPage = isAdmin(principal)
                ? orderRepository.findAllOrderIds(pageable)
                : orderRepository.findOrderIdsByUserId(requireUser(principal.getUsername()).getId(), pageable);

        List<Long> ids = idPage.getContent();
        if (ids.isEmpty()) {
            return PageResponse.of(List.of(), idPage);
        }

        // Step 2: fetch the full graph for just those IDs in one query, then
        // restore the page's ordering (an "IN" query does not guarantee order).
        Map<Long, Order> byId = orderRepository.findWithItemsAndUserByIdIn(ids).stream()
                .collect(Collectors.toMap(Order::getId, Function.identity()));

        List<OrderResponse> content = ids.stream()
                .map(byId::get)
                .filter(Objects::nonNull)
                .map(OrderResponse::from)
                .toList();

        return PageResponse.of(content, idPage);
    }

    @Transactional(readOnly = true)
    public OrderResponse findById(UserDetails principal, Long id) {
        Order order = orderRepository.findWithItemsById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Order", id));
        assertCanAccess(principal, order);
        return OrderResponse.from(order);
    }

    /**
     * Admin-driven status transition along the legal lifecycle (e.g. PAID -> SHIPPED).
     * Cancellation is deliberately not allowed here because it must restock items;
     * callers must use {@link #cancel} instead.
     */
    @Transactional
    public OrderResponse updateStatus(Long id, OrderStatus newStatus) {
        Order order = orderRepository.findWithItemsById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Order", id));

        if (newStatus == OrderStatus.CANCELLED) {
            throw new BusinessRuleException(
                    "Use POST /api/v1/orders/" + id + "/cancel to cancel an order");
        }
        if (!order.getStatus().canTransitionTo(newStatus)) {
            throw new BusinessRuleException(
                    "Illegal status transition: %s -> %s".formatted(order.getStatus(), newStatus));
        }

        order.setStatus(newStatus);
        return OrderResponse.from(orderRepository.save(order));
    }

    /** Cancels an order and returns its reserved stock to the catalog. */
    @Transactional
    public OrderResponse cancel(UserDetails principal, Long id) {
        Order order = orderRepository.findWithItemsById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Order", id));
        assertCanAccess(principal, order);

        if (order.getStatus() == OrderStatus.SHIPPED
                || order.getStatus() == OrderStatus.DELIVERED) {
            throw new BusinessRuleException("Cannot cancel an order that has already been " + order.getStatus());
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            return OrderResponse.from(order);
        }

        order.getItems().forEach(item ->
                productRepository.incrementStock(item.getProductId(), item.getQuantity()));

        order.setStatus(OrderStatus.CANCELLED);
        return OrderResponse.from(orderRepository.save(order));
    }

    private User requireUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    private void assertCanAccess(UserDetails principal, Order order) {
        if (isAdmin(principal)) {
            return;
        }
        if (!order.getUser().getEmail().equals(principal.getUsername())) {
            throw new AccessDeniedException("You can only access your own orders");
        }
    }

    private boolean isAdmin(UserDetails principal) {
        return principal.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
