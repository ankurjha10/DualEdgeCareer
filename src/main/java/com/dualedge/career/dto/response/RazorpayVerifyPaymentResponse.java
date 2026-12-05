package com.dualedge.career.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RazorpayVerifyPaymentResponse(
        boolean verified,
        String status,
        String message,
        @JsonProperty("razorpay_order_id") String razorpayOrderId,
        @JsonProperty("razorpay_payment_id") String razorpayPaymentId
) {
}
