package com.elibrary.book_service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.elibrary.book_service.dto.BookDto;
import com.elibrary.book_service.service.BookService;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookService bookService;
    
    // Constructor Injection - Spring IoC
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }
    
    // ENDPOINT 1: Create New Book
    @PostMapping
    public ResponseEntity<BookDto> createBook(@RequestBody BookDto bookDTO) {
        BookDto created = bookService.createBook(bookDTO);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }
    
    // ENDPOINT 2: Get All Books
    @GetMapping
    public ResponseEntity<List<BookDto>> getAllBooks() {
        return ResponseEntity.ok(bookService.getAllBooks());
    }
    
    // ENDPOINT 3: Get Available Books Only
    @GetMapping("/available")
    public ResponseEntity<List<BookDto>> getAvailableBooks() {
        return ResponseEntity.ok(bookService.getAvailableBooks());
    }
    
    // Helper endpoint untuk Loan Service
    @PutMapping("/{id}/update-copies")
    public ResponseEntity<Void> updateCopies(
            @PathVariable Long id, 
            @RequestParam int change) {
        bookService.updateAvailableCopies(id, change);
        return ResponseEntity.ok().build();
    }
}
