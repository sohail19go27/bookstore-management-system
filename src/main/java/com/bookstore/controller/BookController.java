package com.bookstore.controller;

import com.bookstore.dto.BookDTO;
import com.bookstore.service.BookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for book management endpoints
 */
@Slf4j
@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    /**
     * Get all books with pagination
     *
     * @param pageable the pagination information
     * @return ResponseEntity with Page of Books and HTTP 200 OK status
     */
    @GetMapping
    public ResponseEntity<Page<BookDTO>> getAllBooks(Pageable pageable) {
        log.info("Fetching all books with pagination");
        Page<BookDTO> books = bookService.getAllBooks(pageable);
        return ResponseEntity.ok(books);
    }

    /**
     * Get a single book by ID
     *
     * @param id the book ID
     * @return ResponseEntity with BookDTO and HTTP 200 OK status
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getBookById(@PathVariable Long id) {
        try {
            log.info("Fetching book with ID: {}", id);
            BookDTO book = bookService.getBookById(id);
            return ResponseEntity.ok(book);
        } catch (IllegalArgumentException ex) {
            log.error("Book not found: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("NOT_FOUND", ex.getMessage()));
        }
    }

    /**
     * Search books by title or author
     *
     * @param searchTerm the search term
     * @param pageable the pagination information
     * @return ResponseEntity with Page of Books and HTTP 200 OK status
     */
    @GetMapping("/search")
    public ResponseEntity<Page<BookDTO>> searchBooks(
            @RequestParam String searchTerm,
            Pageable pageable) {
        log.info("Searching books with term: {}", searchTerm);
        Page<BookDTO> books = bookService.searchBooks(searchTerm, pageable);
        return ResponseEntity.ok(books);
    }

    /**
     * Create a new book (Admin only)
     *
     * @param bookDTO the book data
     * @return ResponseEntity with created BookDTO and HTTP 201 Created status
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createBook(@RequestBody BookDTO bookDTO) {
        try {
            log.info("Creating new book: {}", bookDTO.getTitle());
            BookDTO createdBook = bookService.createBook(bookDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdBook);
        } catch (IllegalArgumentException ex) {
            log.error("Failed to create book: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("BAD_REQUEST", ex.getMessage()));
        } catch (Exception ex) {
            log.error("Unexpected error creating book: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("INTERNAL_SERVER_ERROR", "Failed to create book"));
        }
    }

    /**
     * Update an existing book (Admin only)
     *
     * @param id the book ID
     * @param bookDTO the updated book data
     * @return ResponseEntity with updated BookDTO and HTTP 200 OK status
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateBook(@PathVariable Long id, @RequestBody BookDTO bookDTO) {
        try {
            log.info("Updating book with ID: {}", id);
            BookDTO updatedBook = bookService.updateBook(id, bookDTO);
            return ResponseEntity.ok(updatedBook);
        } catch (IllegalArgumentException ex) {
            log.error("Failed to update book: {}", ex.getMessage());
            if (ex.getMessage().contains("not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ErrorResponse("NOT_FOUND", ex.getMessage()));
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("BAD_REQUEST", ex.getMessage()));
        } catch (Exception ex) {
            log.error("Unexpected error updating book: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("INTERNAL_SERVER_ERROR", "Failed to update book"));
        }
    }

    /**
     * Delete a book (Admin only)
     *
     * @param id the book ID
     * @return ResponseEntity with HTTP 204 No Content status
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteBook(@PathVariable Long id) {
        try {
            log.info("Deleting book with ID: {}", id);
            bookService.deleteBook(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException ex) {
            log.error("Failed to delete book: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("NOT_FOUND", ex.getMessage()));
        } catch (Exception ex) {
            log.error("Unexpected error deleting book: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("INTERNAL_SERVER_ERROR", "Failed to delete book"));
        }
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
