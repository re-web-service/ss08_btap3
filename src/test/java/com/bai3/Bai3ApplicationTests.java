package com.bai3;

import com.bai3.dto.PaymentRequest;
import com.bai3.dto.PaymentResponse;
import com.bai3.dto.RefundRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class Bai3ApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testDomesticPaymentSuccess() throws Exception {
        PaymentRequest request = new PaymentRequest(500000.0, "VND");

        mockMvc.perform(post("/api/payments/domestic")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.message").value("Domestic payment processed successfully"));
    }

    @Test
    public void testInternationalPaymentWithValidOtp() throws Exception {
        PaymentRequest request = new PaymentRequest(200.0, "USD");

        mockMvc.perform(post("/api/payments/international")
                .header("X-OTP", "123456")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.message").containsString("International payment processed successfully"));
    }

    @Test
    public void testInternationalPaymentWithInvalidOtp() throws Exception {
        PaymentRequest request = new PaymentRequest(200.0, "USD");

        mockMvc.perform(post("/api/payments/international")
                .header("X-OTP", "wrong-otp")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("OTP_VALIDATION_FAILED"))
                .andExpect(jsonPath("$.message").value("Invalid OTP. Transaction rejected."));
    }

    @Test
    public void testInternationalPaymentWithoutOtp() throws Exception {
        PaymentRequest request = new PaymentRequest(200.0, "USD");

        mockMvc.perform(post("/api/payments/international")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("OTP_VALIDATION_FAILED"));
    }

    @Test
    public void testRefundWithValidManagerRole() throws Exception {
        // First create a transaction
        PaymentRequest paymentRequest = new PaymentRequest(100.0, "USD");
        String createTransactionResponse = mockMvc.perform(post("/api/payments/domestic")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(paymentRequest)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        PaymentResponse paymentResponse = objectMapper.readValue(createTransactionResponse, PaymentResponse.class);
        String transactionCode = paymentResponse.getTransactionCode();

        // Now process refund with valid manager role
        RefundRequest refundRequest = new RefundRequest(transactionCode, 100.0);

        mockMvc.perform(post("/api/payments/refund")
                .header("X-Role", "MANAGER")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(refundRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.message").value("Refund processed successfully with manager approval"));
    }

    @Test
    public void testRefundWithInvalidRole() throws Exception {
        RefundRequest request = new RefundRequest("TXN123", 100.0);

        mockMvc.perform(post("/api/payments/refund")
                .header("X-Role", "USER")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("UNAUTHORIZED_ACCESS"))
                .andExpect(jsonPath("$.message").value("Only MANAGER can approve refunds. Access denied."));
    }

    @Test
    public void testRefundWithoutRole() throws Exception {
        RefundRequest request = new RefundRequest("TXN123", 100.0);

        mockMvc.perform(post("/api/payments/refund")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("UNAUTHORIZED_ACCESS"));
    }

    @Test
    public void testRefundWithInvalidTransactionCode() throws Exception {
        RefundRequest request = new RefundRequest("INVALID' OR '1'='1", 100.0);

        mockMvc.perform(post("/api/payments/refund")
                .header("X-Role", "MANAGER")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.message").containsString("Transaction code must be in format"));
    }

    @Test
    public void testRefundWithValidTransactionCodeFormat() throws Exception {
        RefundRequest request = new RefundRequest("TXN123456", 100.0);

        mockMvc.perform(post("/api/payments/refund")
                .header("X-Role", "MANAGER")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("INTERNAL_ERROR"));
    }
}
