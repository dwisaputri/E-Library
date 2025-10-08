package com.elibrary.analytics.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;

@Repository
public class AnalyticsRepository {
    @PersistenceContext
    private EntityManager entityManager;
    
    // DEMONSTRASI NATIVE SQL QUERY #3
    // Complex JOIN with aggregation - Popular Books
    public List<Object[]> getPopularBooks() {
        String sql = 
            "SELECT " +
            "    b.id AS book_id, " +
            "    b.title, " +
            "    b.author, " +
            "    COUNT(l.id) AS loan_count " +
            "FROM books b " +
            "LEFT JOIN loans l ON b.id = l.book_id " +
            "GROUP BY b.id, b.title, b.author " +
            "ORDER BY loan_count DESC";
        
        Query query = entityManager.createNativeQuery(sql);
        return query.getResultList();
    }
    
    // DEMONSTRASI NATIVE SQL QUERY #4
    // Aggregation with CASE statements - Loan Summary
    public Object[] getLoanSummary() {
        String sql = 
            "SELECT " +
            "    COUNT(*) AS total_loans, " +
            "    COUNT(CASE WHEN status = 'ACTIVE' THEN 1 END) AS active_loans, " +
            "    COUNT(CASE WHEN status = 'RETURNED' THEN 1 END) AS returned_loans " +
            "FROM loans";
        
        Query query = entityManager.createNativeQuery(sql);
        return (Object[]) query.getSingleResult();
    }
    
    // DEMONSTRASI NATIVE SQL QUERY #5
    // Complex JOIN with GROUP BY - Category Statistics
    public List<Object[]> getCategoryStatistics() {
        String sql = 
            "SELECT " +
            "    b.category, " +
            "    COUNT(DISTINCT b.id) AS total_books, " +
            "    COUNT(l.id) AS total_loans " +
            "FROM books b " +
            "LEFT JOIN loans l ON b.id = l.book_id " +
            "WHERE b.category IS NOT NULL " +
            "GROUP BY b.category " +
            "ORDER BY total_loans DESC";
        
        Query query = entityManager.createNativeQuery(sql);
        return query.getResultList();
    }
}
