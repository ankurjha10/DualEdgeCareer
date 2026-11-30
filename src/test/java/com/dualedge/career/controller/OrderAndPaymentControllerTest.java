package com.dualedge.career.controller;

import com.dualedge.career.dto.request.CreateOrderRequest;
import com.dualedge.career.dto.request.PaymentCallbackRequest;
import com.dualedge.career.dto.response.PaymentResponse;
import com.dualedge.career.entity.Order;
import com.dualedge.career.entity.Payment;
import com.dualedge.career.entity.Users;
import com.dualedge.career.entity.enums.OrderStatus;
import com.dualedge.career.entity.enums.PaymentStatus;
import com.dualedge.career.exception.GlobalExceptionHandler;
import com.dualedge.career.service.OrderAndPaymentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderAndPaymentController.class)
@Import(GlobalExceptionHandler.class)
class OrderAndPaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderAndPaymentService orderAndPaymentService;

    @Test
    void createOrderReturns201AndEnvelopedResponse() throws Exception {
        UUID orderId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Users user = Users.builder().id(userId).build();
        Order order = Order.builder()
                .id(orderId)
                .orderNumber("DEC-123456789012")
                .user(user)
                .subtotalAmount(BigDecimal.valueOf(1000))
                .discountAmount(BigDecimal.ZERO)
                .gstAmount(BigDecimal.valueOf(180))
                .totalAmount(BigDecimal.valueOf(1180))
                .orderStatus(OrderStatus.PENDING_PAYMENT)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        when(orderAndPaymentService.createOrder(any(CreateOrderRequest.class))).thenReturn(order);

        String json = """
                {
                    "userId": "%s",
                    "discountAmount": 0,
                    "items": [
                        {
                            "itemType": "STUDY_MATERIAL",
                            "productId": "%s",
                            "quantity": 1
                        }
                    ]
                }
                """.formatted(userId, UUID.randomUUID());

        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.orderNumber").value("DEC-123456789012"))
                .andExpect(jsonPath("$.data.totalAmount").value(1180));
    }

    @Test
    void paymentCallbackReturns200() throws Exception {
        UUID paymentId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        Order order = Order.builder().id(orderId).build();
        Payment payment = Payment.builder()
                .id(paymentId)
                .order(order)
                .paymentGateway("RAZORPAY")
                .gatewayOrderId("GW-ORD-1")
                .transactionId("pay_123")
                .amount(BigDecimal.valueOf(1180))
                .currency("INR")
                .paymentMethod("UPI")
                .paymentStatus(PaymentStatus.SUCCESS)
                .paidAt(Instant.now())
                .createdAt(Instant.now())
                .build();

        when(orderAndPaymentService.handlePaymentCallback(any(PaymentCallbackRequest.class)))
                .thenReturn(payment);

        String json = """
                {
                    "gatewayOrderId": "GW-ORD-1",
                    "transactionId": "pay_123",
                    "paymentMethod": "UPI",
                    "paymentStatus": "SUCCESS"
                }
                """;

        mockMvc.perform(post("/api/v1/orders/payments/callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.paymentStatus").value("SUCCESS"))
                .andExpect(jsonPath("$.data.transactionId").value("pay_123"));
    }
}
