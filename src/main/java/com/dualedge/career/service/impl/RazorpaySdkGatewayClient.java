package com.dualedge.career.service.impl;

import com.dualedge.career.config.RazorpayProperties;
import com.dualedge.career.exception.PaymentGatewayAuthException;
import com.dualedge.career.exception.PaymentGatewayException;
import com.dualedge.career.service.RazorpayGatewayClient;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
@RequiredArgsConstructor
public class RazorpaySdkGatewayClient implements RazorpayGatewayClient {

    private final RazorpayProperties razorpayProperties;

    @Override
    public RazorpayOrderResult createOrder(long amountPaise, String currency, String receipt) {
        if (!razorpayProperties.hasCredentials()) {
            throw new PaymentGatewayAuthException("Razorpay credentials are not configured");
        }

        try {
            RazorpayClient client = new RazorpayClient(
                    razorpayProperties.getKeyId(),
                    razorpayProperties.getKeySecret()
            );

            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", amountPaise);
            orderRequest.put("currency", currency);
            orderRequest.put("receipt", receipt);

            Order order = client.orders.create(orderRequest);
            JSONObject orderJson = order.toJson();

            return new RazorpayOrderResult(
                    orderJson.getString("id"),
                    orderJson.getLong("amount"),
                    orderJson.getString("currency"),
                    orderJson.optString("receipt", receipt)
            );
        } catch (RazorpayException ex) {
            if (isAuthenticationError(ex)) {
                throw new PaymentGatewayAuthException("Razorpay authentication failed: " + ex.getMessage(), ex);
            }
            throw new PaymentGatewayException("Failed to create Razorpay order: " + ex.getMessage(), ex);
        }
    }

    private boolean isAuthenticationError(RazorpayException ex) {
        String msg = ex.getMessage();
        if (msg == null) {
            return false;
        }
        String normalized = msg.toLowerCase(Locale.ROOT);
        return normalized.contains("authentication failed")
                || normalized.contains("status code: 401")
                || normalized.contains("invalid api key");
    }
}
