package com.dualedge.career.controller;

import com.dualedge.career.dto.request.RazorpayCreateOrderRequest;
import com.dualedge.career.dto.request.RazorpayVerifyPaymentRequest;
import com.dualedge.career.dto.response.RazorpayConfigResponse;
import com.dualedge.career.dto.response.RazorpayCreateOrderResponse;
import com.dualedge.career.dto.response.RazorpayVerifyPaymentResponse;
import com.dualedge.career.service.RazorpayCheckoutService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class RazorpayCheckoutController {

    private final RazorpayCheckoutService razorpayCheckoutService;

    @GetMapping("/razorpay-key")
    public ResponseEntity<RazorpayConfigResponse> getCheckoutConfig() {
        return ResponseEntity.ok(razorpayCheckoutService.getCheckoutConfig());
    }

    @PostMapping("/create-order")
    public ResponseEntity<RazorpayCreateOrderResponse> createOrder(
            @Valid @RequestBody RazorpayCreateOrderRequest request
    ) {
        return ResponseEntity.ok(razorpayCheckoutService.createOrder(request));
    }

    @PostMapping("/verify-payment")
    public ResponseEntity<RazorpayVerifyPaymentResponse> verifyPayment(
            @Valid @RequestBody RazorpayVerifyPaymentRequest request
    ) {
        return ResponseEntity.ok(razorpayCheckoutService.verifyPayment(request));
    }
}
