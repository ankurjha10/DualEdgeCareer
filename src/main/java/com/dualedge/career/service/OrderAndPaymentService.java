package com.dualedge.career.service;

import com.dualedge.career.dto.request.CreateOrderRequest;
import com.dualedge.career.dto.request.PaymentCallbackRequest;
import com.dualedge.career.entity.Order;
import com.dualedge.career.entity.OrderItem;
import com.dualedge.career.entity.Payment;

import java.util.List;
import java.util.UUID;

public interface OrderAndPaymentService {

    Order createOrder(CreateOrderRequest request);

    Order getOrderById(UUID orderId);

    List<Order> getOrdersByUser(UUID userId);

    List<OrderItem> getOrderItems(UUID orderId);

    Payment initiatePayment(UUID orderId, String paymentGateway, String gatewayOrderId);

    Payment handlePaymentCallback(PaymentCallbackRequest callback);
}
