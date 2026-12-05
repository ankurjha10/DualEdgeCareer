package com.dualedge.career.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RazorpayCreateOrderResponse(
        @JsonProperty("order_id") String orderId,
        long amount,
        String currency,
        String receipt,
        @JsonProperty("key_id") String keyId
) {
}
