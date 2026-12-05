package com.dualedge.career.controller;

import com.dualedge.career.dto.request.RazorpayCreateOrderRequest;
import com.dualedge.career.dto.request.RazorpayVerifyPaymentRequest;
import com.dualedge.career.dto.response.RazorpayConfigResponse;
import com.dualedge.career.dto.response.RazorpayCreateOrderResponse;
import com.dualedge.career.dto.response.RazorpayVerifyPaymentResponse;
import com.dualedge.career.exception.BusinessValidationException;
import com.dualedge.career.exception.GlobalExceptionHandler;
import com.dualedge.career.exception.PaymentGatewayAuthException;
import com.dualedge.career.exception.PaymentGatewayException;
import com.dualedge.career.service.RazorpayCheckoutService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RazorpayCheckoutController.class)
@Import(GlobalExceptionHandler.class)
class RazorpayCheckoutControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RazorpayCheckoutService razorpayCheckoutService;

    @Test
    void getRazorpayKeyReturnsPublicKeyOnly() throws Exception {
        when(razorpayCheckoutService.getCheckoutConfig())
                .thenReturn(new RazorpayConfigResponse("rzp_test_public"));

        mockMvc.perform(get("/api/razorpay-key"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.key_id").value("rzp_test_public"))
                .andExpect(jsonPath("$.key_secret").doesNotExist());
    }

    @Test
    void createOrderReturns200WithOrderDetails() throws Exception {
        when(razorpayCheckoutService.createOrder(any(RazorpayCreateOrderRequest.class)))
                .thenReturn(new RazorpayCreateOrderResponse("order_9A33XWu170gUtm", 50000L, "INR", "rcpt_1", "rzp_test_public"));

        String json = """
                {
                    "amount": 50000,
                    "currency": "INR",
                    "receipt": "rcpt_1"
                }
                """;

        mockMvc.perform(post("/api/create-order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.order_id").value("order_9A33XWu170gUtm"))
                .andExpect(jsonPath("$.amount").value(50000))
                .andExpect(jsonPath("$.currency").value("INR"));
    }

    @Test
    void createOrderBelowMinimumReturns400() throws Exception {
        String json = """
                {
                    "amount": 99,
                    "currency": "INR",
                    "receipt": "rcpt_low"
                }
                """;

        mockMvc.perform(post("/api/create-order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.amount").exists());
    }

    @Test
    void createOrderAuthFailureReturns401() throws Exception {
        when(razorpayCheckoutService.createOrder(any(RazorpayCreateOrderRequest.class)))
                .thenThrow(new PaymentGatewayAuthException("Razorpay authentication failed"));

        String json = """
                {
                    "amount": 1000,
                    "currency": "INR"
                }
                """;

        mockMvc.perform(post("/api/create-order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void createOrderGatewayFailureReturns500() throws Exception {
        when(razorpayCheckoutService.createOrder(any(RazorpayCreateOrderRequest.class)))
                .thenThrow(new PaymentGatewayException("Razorpay API error"));

        String json = """
                {
                    "amount": 1000,
                    "currency": "INR"
                }
                """;

        mockMvc.perform(post("/api/create-order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

    @Test
    void verifyPaymentReturns200WhenValid() throws Exception {
        when(razorpayCheckoutService.verifyPayment(any(RazorpayVerifyPaymentRequest.class)))
                .thenReturn(new RazorpayVerifyPaymentResponse(
                        true,
                        "SUCCESS",
                        "Payment signature verified successfully",
                        "order_123",
                        "pay_456"
                ));

        String json = """
                {
                    "razorpay_order_id": "order_123",
                    "razorpay_payment_id": "pay_456",
                    "razorpay_signature": "valid_sig"
                }
                """;

        mockMvc.perform(post("/api/verify-payment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verified").value(true))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.razorpay_order_id").value("order_123"))
                .andExpect(jsonPath("$.razorpay_payment_id").value("pay_456"));
    }

    @Test
    void verifyPaymentReturns400OnMissingFields() throws Exception {
        String json = """
                {
                    "razorpay_order_id": "order_123",
                    "razorpay_payment_id": "pay_456"
                }
                """;

        mockMvc.perform(post("/api/verify-payment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.razorpaySignature").exists());
    }

    @Test
    void verifyPaymentReturns400OnSignatureMismatch() throws Exception {
        when(razorpayCheckoutService.verifyPayment(any(RazorpayVerifyPaymentRequest.class)))
                .thenThrow(new BusinessValidationException("Invalid Razorpay payment signature"));

        String json = """
                {
                    "razorpay_order_id": "order_123",
                    "razorpay_payment_id": "pay_456",
                    "razorpay_signature": "bad_sig"
                }
                """;

        mockMvc.perform(post("/api/verify-payment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid Razorpay payment signature"));
    }
}
