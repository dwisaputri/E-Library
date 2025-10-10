package com.elibrary.book_service.controller;

import com.elibrary.book_service.dto.ApiResponse;
import com.elibrary.book_service.dto.BookDto;
import com.elibrary.book_service.service.BookService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Book Management", description = "APIs untuk mengelola buku perpustakaan")
public class BookController {
    
    private final BookService bookService;
    
    // ENDPOINT 1: Create New Book
    @PostMapping
    @Operation(
        summary = "Create New Book",
        description = "Menambahkan buku baru ke perpustakaan dengan informasi lengkap"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201", 
            description = "Book created successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Invalid request parameters",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "500", 
            description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<ApiResponse<BookDto>> createBook(
            @Parameter(description = "Book data to create", required = true)
            @Valid @RequestBody BookDto bookDTO) {
        
        log.info("=== CREATE BOOK ===");
        log.info("Book: {}", bookDTO.getTitle());
        
        try {
            BookDto created = bookService.createBook(bookDTO);
            log.info("Book created successfully with ID: {}", created.getId());
            
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Book created successfully", created));
                    
        } catch (Exception e) {
            log.error("Error creating book", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to create book: " + e.getMessage()));
        }
    }
    
    // ENDPOINT 2: Get All Books
    @GetMapping
    @Operation(
        summary = "Get All Books",
        description = "Mengambil semua data buku yang tersedia di perpustakaan"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Books retrieved successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "500", 
            description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<ApiResponse<List<BookDto>>> getAllBooks() {
        
        log.info("=== GET ALL BOOKS ===");
        
        try {
            List<BookDto> books = bookService.getAllBooks();
            log.info("Retrieved {} books", books.size());
            
            return ResponseEntity.ok(
                ApiResponse.success("Books retrieved successfully", books)
            );
            
        } catch (Exception e) {
            log.error("Error retrieving books", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve books: " + e.getMessage()));
        }
    }
    
    // ENDPOINT 3: Get Available Books Only
    @GetMapping("/available")
    @Operation(
        summary = "Get Available Books",
        description = "Mengambil daftar buku yang masih tersedia untuk dipinjam (availableCopies > 0)"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Available books retrieved successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "500", 
            description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<ApiResponse<List<BookDto>>> getAvailableBooks() {
        
        log.info("=== GET AVAILABLE BOOKS ===");
        
        try {
            List<BookDto> books = bookService.getAvailableBooks();
            log.info("Retrieved {} available books", books.size());
            
            return ResponseEntity.ok(
                ApiResponse.success("Available books retrieved successfully", books)
            );
            
        } catch (Exception e) {
            log.error("Error retrieving available books", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve available books: " + e.getMessage()));
        }
    }
    
    // Helper endpoint untuk Loan Service
    @PutMapping("/{id}/update-copies")
    @Operation(
        summary = "Update Book Copies",
        description = "Internal endpoint untuk update jumlah available copies (dipanggil oleh Loan Service)"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Copies updated successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Invalid request or no available copies",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Book not found",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<ApiResponse<Void>> updateCopies(
            @Parameter(description = "Book ID", required = true)
            @PathVariable Long id,
            @Parameter(description = "Change amount (-1 for borrow, +1 for return)", required = true) 
            @RequestParam int change) {
        
        log.info("=== UPDATE BOOK COPIES ===");
        log.info("Book ID: {}, Change: {}", id, change);
        
        try {
            bookService.updateAvailableCopies(id, change);
            log.info("Book copies updated successfully");
            
            return ResponseEntity.ok(
                ApiResponse.success("Book copies updated successfully", null)
            );
            
        } catch (RuntimeException e) {
            log.error("Error updating book copies", e);
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
                    
        } catch (Exception e) {
            log.error("Unexpected error updating book copies", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to update book copies: " + e.getMessage()));
        }
    }
}