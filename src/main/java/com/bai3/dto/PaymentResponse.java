package com.bai3.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {
    private String transactionCode;
    private Double amount;
    private String currency;
    private String status;
    private String message;
}

