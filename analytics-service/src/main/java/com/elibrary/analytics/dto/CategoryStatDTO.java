package com.elibrary.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CategoryStatDTO {
    private String category;
    private Long totalBooks;
    private Long totalLoans;
}
