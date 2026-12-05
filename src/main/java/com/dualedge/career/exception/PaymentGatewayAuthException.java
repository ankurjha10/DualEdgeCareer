package com.dualedge.career.exception;

public class PaymentGatewayAuthException extends RuntimeException {

    public PaymentGatewayAuthException(String message) {
        super(message);
    }

    public PaymentGatewayAuthException(String message, Throwable cause) {
        super(message, cause);
    }
}
