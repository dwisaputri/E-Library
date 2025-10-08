package com.elibrary.loan.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "loans")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Loan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "book_id", nullable = false)
    private Long bookId;
    
    @Column(name = "member_name", nullable = false)
    private String memberName;
    
    @Column(name = "member_email", nullable = false)
    private String memberEmail;
    
    @Column(name = "loan_date")
    private LocalDateTime loanDate;
    
    @Column(name = "due_date", nullable = false)
    private LocalDateTime dueDate;
    
    @Column(name = "return_date")
    private LocalDateTime returnDate;
    
    @Column(nullable = false)
    private String status; // ACTIVE, RETURNED
    
    @PrePersist
    protected void onCreate() {
        loanDate = LocalDateTime.now();
        dueDate = loanDate.plusDays(14); // 14 days loan period
        status = "ACTIVE";
    }
}
