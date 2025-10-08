package com.elibrary.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoanSummaryDTO {
    private Long totalLoans;
    private Long activeLoans;
    private Long returnedLoans;
}
