package com.bookstore.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for Book API requests and responses
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookDTO {

    private Long id;

    private String title;

    private String author;

    private String genre;

    private String isbn;

    private Double price;

    private String description;

    private Integer stockQuantity;

    private String imageUrl;
}
