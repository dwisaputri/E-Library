package com.elibrary.analytics.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.elibrary.analytics.dto.CategoryStatDTO;
import com.elibrary.analytics.dto.LoanSummaryDTO;
import com.elibrary.analytics.dto.PopularBookDTO;
import com.elibrary.analytics.service.AnalyticsService;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {
    private final AnalyticsService analyticsService;
    
    // Constructor Injection - Spring IoC
    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }
    
    // ENDPOINT 1: Get Popular Books
    @GetMapping("/books/popular")
    public ResponseEntity<List<PopularBookDTO>> getPopularBooks() {
        return ResponseEntity.ok(analyticsService.getPopularBooks());
    }
    
    // ENDPOINT 2: Get Loan Summary
    @GetMapping("/loans/summary")
    public ResponseEntity<LoanSummaryDTO> getLoanSummary() {
        return ResponseEntity.ok(analyticsService.getLoanSummary());
    }
    
    // ENDPOINT 3: Get Category Statistics
    @GetMapping("/categories")
    public ResponseEntity<List<CategoryStatDTO>> getCategoryStatistics() {
        return ResponseEntity.ok(analyticsService.getCategoryStatistics());
    }
}
