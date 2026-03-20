package com.bookstore.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for order item request in order creation
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemRequest {

    private Long bookId;

    private Integer quantity;
}
