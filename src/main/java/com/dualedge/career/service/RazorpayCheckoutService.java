package com.dualedge.career.service;

import com.dualedge.career.dto.request.RazorpayCreateOrderRequest;
import com.dualedge.career.dto.request.RazorpayVerifyPaymentRequest;
import com.dualedge.career.dto.response.RazorpayConfigResponse;
import com.dualedge.career.dto.response.RazorpayCreateOrderResponse;
import com.dualedge.career.dto.response.RazorpayVerifyPaymentResponse;

public interface RazorpayCheckoutService {

    RazorpayConfigResponse getCheckoutConfig();

    RazorpayCreateOrderResponse createOrder(RazorpayCreateOrderRequest request);

    RazorpayVerifyPaymentResponse verifyPayment(RazorpayVerifyPaymentRequest request);
}
