package com.elibrary.loan.controller;

import com.elibrary.loan.dto.ApiResponse;
import com.elibrary.loan.dto.LoanDTO;
import com.elibrary.loan.service.LoanService;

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
@RequestMapping("/api/loans")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Loan Management", description = "APIs untuk mengelola peminjaman buku")
public class LoanController {
    
    private final LoanService loanService;
    
    // ENDPOINT 1: Create Loan (Borrow Book)
    @PostMapping
    @Operation(
        summary = "Borrow Book",
        description = "Membuat peminjaman buku baru. Akan otomatis mengurangi availableCopies di Book Service."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201", 
            description = "Loan created successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Invalid request or no available copies",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "500", 
            description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<ApiResponse<LoanDTO>> createLoan(
            @Parameter(description = "Loan data including bookId, memberName, and memberEmail", required = true)
            @Valid @RequestBody LoanDTO loanDTO) {
        
        log.info("=== CREATE LOAN ===");
        log.info("Book ID: {}, Member: {}", loanDTO.getBookId(), loanDTO.getMemberName());
        
        try {
            LoanDTO created = loanService.createLoan(loanDTO);
            log.info("Loan created successfully with ID: {}", created.getId());
            
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Book borrowed successfully", created));
                    
        } catch (RuntimeException e) {
            log.error("Business error creating loan", e);
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
                    
        } catch (Exception e) {
            log.error("Unexpected error creating loan", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to create loan: " + e.getMessage()));
        }
    }
    
    // ENDPOINT 2: Get All Loans
    @GetMapping
    @Operation(
        summary = "Get All Loans",
        description = "Mengambil semua data peminjaman buku (ACTIVE dan RETURNED)"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Loans retrieved successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "500", 
            description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<ApiResponse<List<LoanDTO>>> getAllLoans() {
        
        log.info("=== GET ALL LOANS ===");
        
        try {
            List<LoanDTO> loans = loanService.getAllLoans();
            log.info("Retrieved {} loans", loans.size());
            
            return ResponseEntity.ok(
                ApiResponse.success("Loans retrieved successfully", loans)
            );
            
        } catch (Exception e) {
            log.error("Error retrieving loans", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve loans: " + e.getMessage()));
        }
    }
    
    // ENDPOINT 3: Get Active Loans
    @GetMapping("/active")
    @Operation(
        summary = "Get Active Loans",
        description = "Mengambil daftar peminjaman yang masih aktif (belum dikembalikan)"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Active loans retrieved successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "500", 
            description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<ApiResponse<List<LoanDTO>>> getActiveLoans() {
        
        log.info("=== GET ACTIVE LOANS ===");
        
        try {
            List<LoanDTO> loans = loanService.getActiveLoans();
            log.info("Retrieved {} active loans", loans.size());
            
            return ResponseEntity.ok(
                ApiResponse.success("Active loans retrieved successfully", loans)
            );
            
        } catch (Exception e) {
            log.error("Error retrieving active loans", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve active loans: " + e.getMessage()));
        }
    }
    
    // Helper endpoint: Return Book
    @PutMapping("/{id}/return")
    @Operation(
        summary = "Return Book",
        description = "Mengembalikan buku yang dipinjam. Akan otomatis menambah availableCopies di Book Service."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Book returned successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Book already returned or invalid loan",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Loan not found",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<ApiResponse<LoanDTO>> returnBook(
            @Parameter(description = "Loan ID", required = true)
            @PathVariable Long id) {
        
        log.info("=== RETURN BOOK ===");
        log.info("Loan ID: {}", id);
        
        try {
            LoanDTO returned = loanService.returnBook(id);
            log.info("Book returned successfully");
            
            return ResponseEntity.ok(
                ApiResponse.success("Book returned successfully", returned)
            );
            
        } catch (RuntimeException e) {
            log.error("Business error returning book", e);
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
                    
        } catch (Exception e) {
            log.error("Unexpected error returning book", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to return book: " + e.getMessage()));
        }
    }
}