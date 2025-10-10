package com.elibrary.analytics.controller;

import com.elibrary.analytics.dto.ApiResponse;
import com.elibrary.analytics.dto.CategoryStatDTO;
import com.elibrary.analytics.dto.LoanSummaryDTO;
import com.elibrary.analytics.dto.PopularBookDTO;
import com.elibrary.analytics.service.AnalyticsService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Analytics & Reports", description = "APIs untuk statistik dan laporan perpustakaan")
public class AnalyticsController {
    
    private final AnalyticsService analyticsService;
    
    // ENDPOINT 1: Get Popular Books
    @GetMapping("/books/popular")
    @Operation(
        summary = "Get Popular Books",
        description = "Mengambil daftar buku populer berdasarkan jumlah peminjaman. " +
                     "Menggunakan Complex SQL dengan JOIN dan GROUP BY."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Popular books retrieved successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "500", 
            description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<ApiResponse<List<PopularBookDTO>>> getPopularBooks() {
        
        log.info("=== GET POPULAR BOOKS ===");
        
        try {
            List<PopularBookDTO> books = analyticsService.getPopularBooks();
            log.info("Retrieved {} popular books", books.size());
            
            return ResponseEntity.ok(
                ApiResponse.success("Popular books retrieved successfully", books)
            );
            
        } catch (Exception e) {
            log.error("Error retrieving popular books", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve popular books: " + e.getMessage()));
        }
    }
    
    // ENDPOINT 2: Get Loan Summary
    @GetMapping("/loans/summary")
    @Operation(
        summary = "Get Loan Summary",
        description = "Mengambil ringkasan statistik peminjaman: total, active, dan returned loans. " +
                     "Menggunakan Native SQL dengan CASE statements."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Loan summary retrieved successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "500", 
            description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<ApiResponse<LoanSummaryDTO>> getLoanSummary() {
        
        log.info("=== GET LOAN SUMMARY ===");
        
        try {
            LoanSummaryDTO summary = analyticsService.getLoanSummary();
            log.info("Loan summary: Total={}, Active={}, Returned={}", 
                    summary.getTotalLoans(), 
                    summary.getActiveLoans(), 
                    summary.getReturnedLoans());
            
            return ResponseEntity.ok(
                ApiResponse.success("Loan summary retrieved successfully", summary)
            );
            
        } catch (Exception e) {
            log.error("Error retrieving loan summary", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve loan summary: " + e.getMessage()));
        }
    }
    
    // ENDPOINT 3: Get Category Statistics
    @GetMapping("/categories")
    @Operation(
        summary = "Get Category Statistics",
        description = "Mengambil statistik per kategori buku: jumlah buku dan total peminjaman. " +
                     "Menggunakan Complex SQL JOIN dengan GROUP BY."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Category statistics retrieved successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "500", 
            description = "Internal server error",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<ApiResponse<List<CategoryStatDTO>>> getCategoryStatistics() {
        
        log.info("=== GET CATEGORY STATISTICS ===");
        
        try {
            List<CategoryStatDTO> stats = analyticsService.getCategoryStatistics();
            log.info("Retrieved statistics for {} categories", stats.size());
            
            return ResponseEntity.ok(
                ApiResponse.success("Category statistics retrieved successfully", stats)
            );
            
        } catch (Exception e) {
            log.error("Error retrieving category statistics", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve category statistics: " + e.getMessage()));
        }
    }
}