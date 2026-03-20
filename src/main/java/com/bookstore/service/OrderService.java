package com.bookstore.service;

import com.bookstore.dto.OrderItemRequest;
import com.bookstore.dto.OrderRequest;
import com.bookstore.dto.OrderDTO;
import com.bookstore.dto.OrderItemDTO;
import com.bookstore.exception.InsufficientStockException;
import com.bookstore.exception.ResourceNotFoundException;
import com.bookstore.model.Book;
import com.bookstore.model.Order;
import com.bookstore.model.OrderItem;
import com.bookstore.model.OrderStatus;
import com.bookstore.model.User;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for handling order operations
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final BookRepository bookRepository;

    /**
     * Place an order for a user with the given items
     *
     * @param user the user placing the order
     * @param orderRequest the order request containing order items
     * @return the created Order entity
     * @throws ResourceNotFoundException if a book is not found
     * @throws InsufficientStockException if a book does not have enough stock
     */
    @Transactional
    public Order placeOrder(User user, OrderRequest orderRequest) {
        log.info("Placing order for user: {}", user.getEmail());

        // Validate order has items
        if (orderRequest.getOrderItems() == null || orderRequest.getOrderItems().isEmpty()) {
            log.error("Order request has no items");
            throw new IllegalArgumentException("Order must contain at least one item");
        }

        Double totalPrice = 0.0;
        List<OrderItem> orderItems = new ArrayList<>();

        // Create order
        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);

        // Process each order item
        for (OrderItemRequest itemRequest : orderRequest.getOrderItems()) {
            // Fetch the book
            Book book = bookRepository.findById(itemRequest.getBookId())
                    .orElseThrow(() -> {
                        log.error("Book not found with ID: {}", itemRequest.getBookId());
                        return new ResourceNotFoundException("Book not found with ID: " + itemRequest.getBookId());
                    });

            int requestedQuantity = itemRequest.getQuantity();

            // Verify stock availability
            if (book.getStockQuantity() < requestedQuantity) {
                log.error("Insufficient stock for book: {}. Available: {}, Requested: {}",
                        book.getTitle(), book.getStockQuantity(), requestedQuantity);
                throw new InsufficientStockException(
                        "Insufficient stock for book: " + book.getTitle() +
                                ". Available: " + book.getStockQuantity() +
                                ", Requested: " + requestedQuantity
                );
            }

            // Deduct quantity from stock
            book.setStockQuantity(book.getStockQuantity() - requestedQuantity);
            bookRepository.save(book);

            log.debug("Updated stock for book: {} to {}", book.getTitle(), book.getStockQuantity());

            // Create order item
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setBook(book);
            orderItem.setQuantity(requestedQuantity);
            orderItem.setPrice(book.getPrice());

            orderItems.add(orderItem);

            // Calculate total price
            totalPrice += book.getPrice() * requestedQuantity;
        }

        // Set total price and order items
        order.setTotalPrice(totalPrice);
        order.setOrderItems(orderItems);

        // Save order (order items will be saved due to cascade)
        Order savedOrder = orderRepository.save(order);

        log.info("Order placed successfully for user: {} with total price: {}", user.getEmail(), totalPrice);

        return savedOrder;
    }

    /**
     * Get all orders for a specific user
     *
     * @param userId the user ID
     * @return a list of orders
     */
    public List<Order> getUserOrders(Long userId) {
        log.info("Fetching orders for user ID: {}", userId);
        return orderRepository.findByUserId(userId);
    }

    /**
     * Get order by ID
     *
     * @param orderId the order ID
     * @return the Order entity
     * @throws ResourceNotFoundException if order not found
     */
    public Order getOrderById(Long orderId) {
        log.info("Fetching order with ID: {}", orderId);
        return orderRepository.findById(orderId)
                .orElseThrow(() -> {
                    log.error("Order not found with ID: {}", orderId);
                    return new ResourceNotFoundException("Order not found with ID: " + orderId);
                });
    }

    /**
     * Get all orders (Admin only)
     *
     * @return a list of all orders
     */
    public List<OrderDTO> getAllOrders() {
        log.info("Fetching all orders");
        List<Order> orders = orderRepository.findAll();
        return orders.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Update order status (Admin only)
     *
     * @param orderId the order ID
     * @param newStatus the new order status
     * @return the updated OrderDTO
     * @throws ResourceNotFoundException if order not found
     */
    @Transactional
    public OrderDTO updateOrderStatus(Long orderId, OrderStatus newStatus) {
        log.info("Updating order status for order ID: {} to {}", orderId, newStatus);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> {
                    log.error("Order not found with ID: {}", orderId);
                    return new ResourceNotFoundException("Order not found with ID: " + orderId);
                });

        order.setStatus(newStatus);
        Order updatedOrder = orderRepository.save(order);

        log.info("Order status updated successfully for order ID: {}", orderId);

        return convertToDTO(updatedOrder);
    }

    /**
     * Convert Order entity to OrderDTO
     *
     * @param order the Order entity
     * @return the OrderDTO
     */
    private OrderDTO convertToDTO(Order order) {
        List<OrderItemDTO> orderItemDTOs = order.getOrderItems()
                .stream()
                .map(this::convertOrderItemToDTO)
                .collect(Collectors.toList());

        return OrderDTO.builder()
                .id(order.getId())
                .userId(order.getUser().getId())
                .userEmail(order.getUser().getEmail())
                .orderDate(order.getOrderDate())
                .totalPrice(order.getTotalPrice())
                .status(order.getStatus())
                .orderItems(orderItemDTOs)
                .build();
    }

    /**
     * Convert OrderItem entity to OrderItemDTO
     *
     * @param orderItem the OrderItem entity
     * @return the OrderItemDTO
     */
    private OrderItemDTO convertOrderItemToDTO(OrderItem orderItem) {
        return new OrderItemDTO(
                orderItem.getId(),
                orderItem.getBook().getId(),
                orderItem.getBook().getTitle(),
                orderItem.getQuantity(),
                orderItem.getPrice()
        );
    }
}
