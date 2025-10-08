package com.elibrary.loan.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.elibrary.loan.entity.Loan;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {
    // DEMONSTRASI NATIVE SQL QUERY #2
    // Find active loans
    @Query(value = "SELECT * FROM loans WHERE status = 'ACTIVE' ORDER BY loan_date DESC",
           nativeQuery = true)
    List<Loan> findActiveLoans();
}
