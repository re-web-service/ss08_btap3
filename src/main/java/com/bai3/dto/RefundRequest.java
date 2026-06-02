package com.bai3.dto;

import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RefundRequest {
    @Pattern(regexp = "^TXN\\d{1,10}$", message = "Transaction code must be in format TXNxxxx (only digits allowed)")
    private String transactionCode;
    
    private Double amount;
}

