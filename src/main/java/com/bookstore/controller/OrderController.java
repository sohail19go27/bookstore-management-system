package com.bookstore.controller;

import com.bookstore.dto.OrderDTO;
import com.bookstore.dto.OrderRequest;
import com.bookstore.dto.OrderStatusUpdateRequest;
import com.bookstore.exception.InsufficientStockException;
import com.bookstore.exception.ResourceNotFoundException;
import com.bookstore.model.Order;
import com.bookstore.model.User;
import com.bookstore.repository.UserRepository;
import com.bookstore.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for order management endpoints
 */
@Slf4j
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final UserRepository userRepository;

    /**
     * Place a new order (CUSTOMER and ADMIN)
     *
     * @param orderRequest the order request with items
     * @return ResponseEntity with created OrderDTO and HTTP 201 Created status
     */
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    public ResponseEntity<?> placeOrder(@RequestBody OrderRequest orderRequest) {
        try {
            // Get current authenticated user
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userEmail = authentication.getName();

            log.info("Placing order for user: {}", userEmail);

            User user = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> {
                        log.error("User not found: {}", userEmail);
                        return new ResourceNotFoundException("User not found");
                    });

            Order order = orderService.placeOrder(user, orderRequest);

            // Convert to DTO for response
            OrderDTO orderDTO = convertOrderToDTO(order);

            log.info("Order placed successfully for user: {}", userEmail);

            return ResponseEntity.status(HttpStatus.CREATED).body(orderDTO);

        } catch (ResourceNotFoundException ex) {
            log.error("Resource not found: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("NOT_FOUND", ex.getMessage()));
        } catch (InsufficientStockException ex) {
            log.error("Insufficient stock: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("INSUFFICIENT_STOCK", ex.getMessage()));
        } catch (Exception ex) {
            log.error("Unexpected error placing order: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("INTERNAL_SERVER_ERROR", "Failed to place order"));
        }
    }

    /**
     * Get all orders (ADMIN only)
     *
     * @return ResponseEntity with list of OrderDTOs and HTTP 200 OK status
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<OrderDTO>> getAllOrders() {
        log.info("Fetching all orders");
        List<OrderDTO> orders = orderService.getAllOrders();
        return ResponseEntity.ok(orders);
    }

    /**
     * Get orders for the currently authenticated user
     *
     * @return ResponseEntity with list of user's OrderDTOs and HTTP 200 OK status
     */
    @GetMapping("/my-orders")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    public ResponseEntity<List<OrderDTO>> getMyOrders() {
        try {
            // Get current authenticated user
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userEmail = authentication.getName();

            log.info("Fetching orders for user: {}", userEmail);

            User user = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> {
                        log.error("User not found: {}", userEmail);
                        return new ResourceNotFoundException("User not found");
                    });

            List<Order> userOrders = orderService.getUserOrders(user.getId());
            List<OrderDTO> orderDTOs = userOrders.stream()
                    .map(this::convertOrderToDTO)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(orderDTOs);

        } catch (ResourceNotFoundException ex) {
            log.error("User not found: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    /**
     * Update order status (ADMIN only)
     *
     * @param id the order ID
     * @param statusUpdateRequest the new order status
     * @return ResponseEntity with updated OrderDTO and HTTP 200 OK status
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateOrderStatus(
            @PathVariable Long id,
            @RequestBody OrderStatusUpdateRequest statusUpdateRequest) {
        try {
            log.info("Updating order status for order ID: {} to {}", id, statusUpdateRequest.getStatus());

            OrderDTO updatedOrder = orderService.updateOrderStatus(id, statusUpdateRequest.getStatus());

            log.info("Order status updated successfully for order ID: {}", id);

            return ResponseEntity.ok(updatedOrder);

        } catch (ResourceNotFoundException ex) {
            log.error("Order not found: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("NOT_FOUND", ex.getMessage()));
        } catch (Exception ex) {
            log.error("Unexpected error updating order status: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("INTERNAL_SERVER_ERROR", "Failed to update order status"));
        }
    }

    /**
     * Convert Order entity to OrderDTO
     *
     * @param order the Order entity
     * @return the OrderDTO
     */
    private OrderDTO convertOrderToDTO(Order order) {
        return OrderDTO.builder()
                .id(order.getId())
                .userId(order.getUser().getId())
                .userEmail(order.getUser().getEmail())
                .orderDate(order.getOrderDate())
                .totalPrice(order.getTotalPrice())
                .status(order.getStatus())
                .build();
    }

    /**
     * Error response wrapper
     */
    public static class ErrorResponse {
        public String error;
        public String message;

        public ErrorResponse(String error, String message) {
            this.error = error;
            this.message = message;
        }
    }
}
