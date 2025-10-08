package com.elibrary.loan.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import com.elibrary.loan.dto.LoanDTO;
import com.elibrary.loan.entity.Loan;
import com.elibrary.loan.repository.LoanRepository;

@Service
public class LoanService {
    private final LoanRepository loanRepository;
    private final RestTemplate restTemplate;
    
    @Value("${book.service.url:http://localhost:8081}")
    private String bookServiceUrl;
    
    // Constructor Injection - Spring IoC
    public LoanService(LoanRepository loanRepository, RestTemplate restTemplate) {
        this.loanRepository = loanRepository;
        this.restTemplate = restTemplate;
    }
    
    // ENDPOINT 1: Create Loan (Borrow Book)
    // DEMONSTRASI MICROSERVICES COMMUNICATION
    @Transactional
    public LoanDTO createLoan(LoanDTO loanDTO) {
        // Call Book Service to decrease available copies
        try {
            restTemplate.put(
                bookServiceUrl + "/api/books/" + loanDTO.getBookId() + "/update-copies?change=-1",
                null
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to borrow book: " + e.getMessage());
        }
        
        Loan loan = new Loan();
        loan.setBookId(loanDTO.getBookId());
        loan.setMemberName(loanDTO.getMemberName());
        loan.setMemberEmail(loanDTO.getMemberEmail());
        
        Loan savedLoan = loanRepository.save(loan);
        return convertToDTO(savedLoan);
    }
    
    // ENDPOINT 2: Get All Loans
    // DEMONSTRASI JAVA STREAM - map dan collect
    public List<LoanDTO> getAllLoans() {
        return loanRepository.findAll().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    // ENDPOINT 3: Get Active Loans
    // DEMONSTRASI JAVA STREAM + NATIVE SQL
    public List<LoanDTO> getActiveLoans() {
        return loanRepository.findActiveLoans().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    // Return Book
    @Transactional
    public LoanDTO returnBook(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
            .orElseThrow(() -> new RuntimeException("Loan not found with id: " + loanId));
        
        if ("RETURNED".equals(loan.getStatus())) {
            throw new RuntimeException("Book already returned");
        }
        
        loan.setReturnDate(LocalDateTime.now());
        loan.setStatus("RETURNED");
        
        // Call Book Service to increase available copies
        try {
            restTemplate.put(
                bookServiceUrl + "/api/books/" + loan.getBookId() + "/update-copies?change=1",
                null
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to return book: " + e.getMessage());
        }
        
        Loan updated = loanRepository.save(loan);
        return convertToDTO(updated);
    }
    
    // Convert Entity to DTO
    private LoanDTO convertToDTO(Loan loan) {
        LoanDTO dto = new LoanDTO();
        dto.setId(loan.getId());
        dto.setBookId(loan.getBookId());
        dto.setMemberName(loan.getMemberName());
        dto.setMemberEmail(loan.getMemberEmail());
        dto.setLoanDate(loan.getLoanDate());
        dto.setDueDate(loan.getDueDate());
        dto.setReturnDate(loan.getReturnDate());
        dto.setStatus(loan.getStatus());
        return dto;
    }
}
