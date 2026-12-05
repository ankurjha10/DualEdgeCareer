package com.dualedge.career.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RazorpayConfigResponse(
        @JsonProperty("key_id") String keyId
) {
}
