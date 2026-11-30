package com.dualedge.career.controller;

import com.dualedge.career.dto.request.CreateOrderRequest;
import com.dualedge.career.dto.request.InitiatePaymentRequest;
import com.dualedge.career.dto.request.PaymentCallbackRequest;
import com.dualedge.career.dto.response.ApiResponse;
import com.dualedge.career.dto.response.OrderItemResponse;
import com.dualedge.career.dto.response.OrderResponse;
import com.dualedge.career.dto.response.PaymentResponse;
import com.dualedge.career.entity.Order;
import com.dualedge.career.entity.Payment;
import com.dualedge.career.service.OrderAndPaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderAndPaymentController {

    private final OrderAndPaymentService orderAndPaymentService;

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        Order order = orderAndPaymentService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Order created successfully", OrderResponse.from(order)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(@PathVariable UUID id) {
        Order order = orderAndPaymentService.getOrderById(id);
        return ResponseEntity.ok(ApiResponse.ok(OrderResponse.from(order)));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrdersByUser(@PathVariable UUID userId) {
        List<OrderResponse> responses = orderAndPaymentService.getOrdersByUser(userId)
                .stream()
                .map(OrderResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    @GetMapping("/{id}/items")
    public ResponseEntity<ApiResponse<List<OrderItemResponse>>> getOrderItems(@PathVariable UUID id) {
        List<OrderItemResponse> responses = orderAndPaymentService.getOrderItems(id)
                .stream()
                .map(OrderItemResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    @PostMapping("/{id}/payments/initiate")
    public ResponseEntity<ApiResponse<PaymentResponse>> initiatePayment(
            @PathVariable UUID id,
            @Valid @RequestBody InitiatePaymentRequest request
    ) {
        Payment payment = orderAndPaymentService.initiatePayment(
                id,
                request.paymentGateway(),
                request.gatewayOrderId()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Payment initiated", PaymentResponse.from(payment)));
    }

    @PostMapping("/payments/callback")
    public ResponseEntity<ApiResponse<PaymentResponse>> handlePaymentCallback(
            @Valid @RequestBody PaymentCallbackRequest callback
    ) {
        Payment payment = orderAndPaymentService.handlePaymentCallback(callback);
        return ResponseEntity.ok(ApiResponse.ok("Payment processed successfully", PaymentResponse.from(payment)));
    }
}
