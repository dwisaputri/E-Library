package com.elibrary.book_service.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.elibrary.book_service.dto.BookDto;
import com.elibrary.book_service.entity.Book;
import com.elibrary.book_service.repository.BookRepository;

@Service
public class BookService {
    private final BookRepository bookRepository;
    
    // Constructor Injection - Spring IoC
    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }
    
    // ENDPOINT 1: Create Book
    @Transactional
    public BookDto createBook(BookDto bookDTO) {
        Book book = new Book();
        book.setTitle(bookDTO.getTitle());
        book.setAuthor(bookDTO.getAuthor());
        book.setIsbn(bookDTO.getIsbn());
        book.setCategory(bookDTO.getCategory());
        book.setTotalCopies(bookDTO.getTotalCopies());
        book.setAvailableCopies(bookDTO.getTotalCopies());
        
        Book savedBook = bookRepository.save(book);
        return convertToDTO(savedBook);
    }
    
    // ENDPOINT 2: Get All Books
    // DEMONSTRASI JAVA STREAM - map dan collect
    public List<BookDto> getAllBooks() {
        return bookRepository.findAll().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    // ENDPOINT 3: Get Available Books
    // DEMONSTRASI JAVA STREAM + NATIVE SQL
    public List<BookDto> getAvailableBooks() {
        return bookRepository.findAvailableBooks().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    // Helper: Update book copies (untuk loan service)
    @Transactional
    public void updateAvailableCopies(Long bookId, int change) {
        Book book = bookRepository.findById(bookId)
            .orElseThrow(() -> new RuntimeException("Book not found with id: " + bookId));
        
        int newCopies = book.getAvailableCopies() + change;
        
        if (newCopies < 0) {
            throw new RuntimeException("No available copies for book: " + book.getTitle());
        }
        
        if (newCopies > book.getTotalCopies()) {
            throw new RuntimeException("Available copies cannot exceed total copies");
        }
        
        book.setAvailableCopies(newCopies);
        bookRepository.save(book);
    }
    
    // Convert Entity to DTO
    private BookDto convertToDTO(Book book) {
        BookDto dto = new BookDto();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setAuthor(book.getAuthor());
        dto.setIsbn(book.getIsbn());
        dto.setCategory(book.getCategory());
        dto.setTotalCopies(book.getTotalCopies());
        dto.setAvailableCopies(book.getAvailableCopies());
        return dto;
    }
}
