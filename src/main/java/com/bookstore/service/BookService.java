package com.bookstore.service;

import com.bookstore.dto.BookDTO;
import com.bookstore.model.Book;
import com.bookstore.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for handling book operations
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;

    /**
     * Get all books with pagination
     *
     * @param pageable the pagination information
     * @return a Page of BookDTO
     */
    public Page<BookDTO> getAllBooks(Pageable pageable) {
        Page<Book> books = bookRepository.findAll(pageable);
        List<BookDTO> bookDTOs = books.getContent()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return new PageImpl<>(bookDTOs, pageable, books.getTotalElements());
    }

    /**
     * Get a book by ID
     *
     * @param id the book ID
     * @return the BookDTO
     * @throws IllegalArgumentException if book not found
     */
    public BookDTO getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Book not found with ID: {}", id);
                    return new IllegalArgumentException("Book not found with ID: " + id);
                });

        return convertToDTO(book);
    }

    /**
     * Search books by title or author with pagination
     *
     * @param searchTerm the search term
     * @param pageable the pagination information
     * @return a Page of BookDTO matching the search criteria
     */
    public Page<BookDTO> searchBooks(String searchTerm, Pageable pageable) {
        Page<Book> books = bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(
                searchTerm,
                searchTerm,
                pageable
        );

        List<BookDTO> bookDTOs = books.getContent()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return new PageImpl<>(bookDTOs, pageable, books.getTotalElements());
    }

    /**
     * Create a new book
     *
     * @param bookDTO the book data
     * @return the created BookDTO
     * @throws IllegalArgumentException if ISBN already exists
     */
    public BookDTO createBook(BookDTO bookDTO) {
        // Check if ISBN already exists
        boolean isbnExists = bookRepository.findAll()
                .stream()
                .anyMatch(book -> book.getIsbn().equals(bookDTO.getIsbn()));

        if (isbnExists) {
            log.warn("Book with ISBN {} already exists", bookDTO.getIsbn());
            throw new IllegalArgumentException("Book with ISBN " + bookDTO.getIsbn() + " already exists");
        }

        Book book = convertToEntity(bookDTO);
        Book savedBook = bookRepository.save(book);

        log.info("Book created successfully: {}", savedBook.getTitle());

        return convertToDTO(savedBook);
    }

    /**
     * Update an existing book
     *
     * @param id the book ID
     * @param bookDTO the updated book data
     * @return the updated BookDTO
     * @throws IllegalArgumentException if book not found or ISBN conflict
     */
    public BookDTO updateBook(Long id, BookDTO bookDTO) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Book not found with ID: {}", id);
                    return new IllegalArgumentException("Book not found with ID: " + id);
                });

        // Check if new ISBN conflicts with other books
        if (!book.getIsbn().equals(bookDTO.getIsbn())) {
            boolean isbnExists = bookRepository.findAll()
                    .stream()
                    .anyMatch(b -> b.getIsbn().equals(bookDTO.getIsbn()) && !b.getId().equals(id));

            if (isbnExists) {
                log.warn("Book with ISBN {} already exists", bookDTO.getIsbn());
                throw new IllegalArgumentException("Book with ISBN " + bookDTO.getIsbn() + " already exists");
            }
        }

        // Update book fields
        book.setTitle(bookDTO.getTitle());
        book.setAuthor(bookDTO.getAuthor());
        book.setGenre(bookDTO.getGenre());
        book.setIsbn(bookDTO.getIsbn());
        book.setPrice(bookDTO.getPrice());
        book.setDescription(bookDTO.getDescription());
        book.setStockQuantity(bookDTO.getStockQuantity());
        book.setImageUrl(bookDTO.getImageUrl());

        Book updatedBook = bookRepository.save(book);

        log.info("Book updated successfully: {}", updatedBook.getTitle());

        return convertToDTO(updatedBook);
    }

    /**
     * Delete a book
     *
     * @param id the book ID
     * @throws IllegalArgumentException if book not found
     */
    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Book not found with ID: {}", id);
                    return new IllegalArgumentException("Book not found with ID: " + id);
                });

        bookRepository.delete(book);

        log.info("Book deleted successfully with ID: {}", id);
    }

    /**
     * Convert Book entity to BookDTO
     *
     * @param book the Book entity
     * @return the BookDTO
     */
    private BookDTO convertToDTO(Book book) {
        return new BookDTO(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getGenre(),
                book.getIsbn(),
                book.getPrice(),
                book.getDescription(),
                book.getStockQuantity(),
                book.getImageUrl()
        );
    }

    /**
     * Convert BookDTO to Book entity
     *
     * @param bookDTO the BookDTO
     * @return the Book entity
     */
    private Book convertToEntity(BookDTO bookDTO) {
        Book book = new Book();
        book.setTitle(bookDTO.getTitle());
        book.setAuthor(bookDTO.getAuthor());
        book.setGenre(bookDTO.getGenre());
        book.setIsbn(bookDTO.getIsbn());
        book.setPrice(bookDTO.getPrice());
        book.setDescription(bookDTO.getDescription());
        book.setStockQuantity(bookDTO.getStockQuantity());
        book.setImageUrl(bookDTO.getImageUrl());

        return book;
    }
}
