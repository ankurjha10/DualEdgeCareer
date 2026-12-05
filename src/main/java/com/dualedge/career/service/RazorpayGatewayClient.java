package com.dualedge.career.service;

public interface RazorpayGatewayClient {

    RazorpayOrderResult createOrder(long amountPaise, String currency, String receipt);

    record RazorpayOrderResult(String orderId, long amount, String currency, String receipt) {
    }
}
