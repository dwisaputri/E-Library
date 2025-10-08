package com.elibrary.analytics.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.elibrary.analytics.dto.CategoryStatDTO;
import com.elibrary.analytics.dto.LoanSummaryDTO;
import com.elibrary.analytics.dto.PopularBookDTO;
import com.elibrary.analytics.repository.AnalyticsRepository;

@Service
public class AnalyticsService {
    private final AnalyticsRepository analyticsRepository;
    
    // Constructor Injection - Spring IoC
    public AnalyticsService(AnalyticsRepository analyticsRepository) {
        this.analyticsRepository = analyticsRepository;
    }
    
    // ENDPOINT 1: Get Popular Books
    // DEMONSTRASI JAVA STREAM - map dan collect dengan Native SQL
    public List<PopularBookDTO> getPopularBooks() {
        List<Object[]> results = analyticsRepository.getPopularBooks();
        
        return results.stream()
            .map(row -> new PopularBookDTO(
                ((Number) row[0]).longValue(),  // book_id
                (String) row[1],                 // title
                (String) row[2],                 // author
                ((Number) row[3]).longValue()    // loan_count
            ))
            .collect(Collectors.toList());
    }
    
    // ENDPOINT 2: Get Loan Summary
    public LoanSummaryDTO getLoanSummary() {
        Object[] result = analyticsRepository.getLoanSummary();
        
        return new LoanSummaryDTO(
            ((Number) result[0]).longValue(),  // total_loans
            ((Number) result[1]).longValue(),  // active_loans
            ((Number) result[2]).longValue()   // returned_loans
        );
    }
    
    // ENDPOINT 3: Get Category Statistics
    // DEMONSTRASI JAVA STREAM - grouping dan aggregation
    public List<CategoryStatDTO> getCategoryStatistics() {
        List<Object[]> results = analyticsRepository.getCategoryStatistics();
        
        return results.stream()
            .map(row -> new CategoryStatDTO(
                (String) row[0],                 // category
                ((Number) row[1]).longValue(),   // total_books
                ((Number) row[2]).longValue()    // total_loans
            ))
            .collect(Collectors.toList());
    }
}
