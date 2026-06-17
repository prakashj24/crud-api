package com.learning.crudapi.order;

import com.learning.crudapi.common.dto.PageResponse;
import com.learning.crudapi.order.dto.CreateOrderRequest;
import com.learning.crudapi.order.dto.OrderResponse;
import com.learning.crudapi.order.dto.UpdateOrderStatusRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/orders")
@Tag(name = "Orders", description = "Place and track orders; admins manage all orders")
@SecurityRequirement(name = "bearerAuth")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @Operation(summary = "Place a new order for the authenticated user")
    @PostMapping
    public ResponseEntity<OrderResponse> create(@AuthenticationPrincipal UserDetails principal,
                                                @Valid @RequestBody CreateOrderRequest request) {
        OrderResponse created = orderService.create(principal, request);
        return ResponseEntity.created(URI.create("/api/v1/orders/" + created.id())).body(created);
    }

    @Operation(summary = "List orders: your own, or all orders if you are an admin")
    @GetMapping
    public PageResponse<OrderResponse> list(
            @AuthenticationPrincipal UserDetails principal,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return orderService.findForCaller(principal, pageable);
    }

    @Operation(summary = "Get a single order (owner or admin only)")
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getById(@AuthenticationPrincipal UserDetails principal,
                                                 @PathVariable Long id) {
        return ResponseEntity.ok(orderService.findById(principal, id));
    }

    @Operation(summary = "Update an order's status (admin only)")
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateStatus(@PathVariable Long id,
                                                      @Valid @RequestBody UpdateOrderStatusRequest request) {
        return ResponseEntity.ok(orderService.updateStatus(id, request.status()));
    }

    @Operation(summary = "Cancel an order and restock its items (owner or admin)")
    @PostMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancel(@AuthenticationPrincipal UserDetails principal,
                                                @PathVariable Long id) {
        return ResponseEntity.ok(orderService.cancel(principal, id));
    }
}
