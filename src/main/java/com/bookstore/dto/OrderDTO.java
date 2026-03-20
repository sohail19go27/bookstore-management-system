package com.bookstore.dto;

import com.bookstore.model.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for Order API response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDTO {

    private Long id;

    private Long userId;

    private String userEmail;

    private LocalDateTime orderDate;

    private Double totalPrice;

    private OrderStatus status;

    private List<OrderItemDTO> orderItems;
}
