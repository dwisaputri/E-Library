package com.elibrary.book_service.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.elibrary.book_service.entity.Book;

@Repository
public interface BookRepository extends JpaRepository<Book, Long>{
    // DEMONSTRASI NATIVE SQL QUERY #1
    // Find available books
    @Query(value = "SELECT * FROM Books WHERE available_copies > 0 ORDER BY title", 
           nativeQuery = true)
    List<Book> findAvailableBooks();
}
