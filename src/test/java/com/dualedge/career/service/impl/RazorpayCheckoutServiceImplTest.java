package com.dualedge.career.service.impl;

import com.dualedge.career.config.RazorpayProperties;
import com.dualedge.career.dto.request.PaymentCallbackRequest;
import com.dualedge.career.dto.request.RazorpayCreateOrderRequest;
import com.dualedge.career.dto.request.RazorpayVerifyPaymentRequest;
import com.dualedge.career.dto.response.RazorpayCreateOrderResponse;
import com.dualedge.career.dto.response.RazorpayVerifyPaymentResponse;
import com.dualedge.career.entity.Payment;
import com.dualedge.career.entity.enums.PaymentStatus;
import com.dualedge.career.exception.BusinessValidationException;
import com.dualedge.career.exception.PaymentGatewayAuthException;
import com.dualedge.career.repository.PaymentRepository;
import com.dualedge.career.service.OrderAndPaymentService;
import com.dualedge.career.service.RazorpayGatewayClient;
import com.razorpay.Utils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RazorpayCheckoutServiceImplTest {

    private static final String TEST_KEY_ID = "rzp_test_unit_key";
    private static final String TEST_KEY_SECRET = "unit_test_secret_123";

    @Mock
    private RazorpayGatewayClient gatewayClient;

    @Mock
    private OrderAndPaymentService orderAndPaymentService;

    @Mock
    private PaymentRepository paymentRepository;

    private RazorpayProperties properties;
    private RazorpayCheckoutServiceImpl service;

    @BeforeEach
    void setUp() {
        properties = new RazorpayProperties();
        properties.setKeyId(TEST_KEY_ID);
        properties.setKeySecret(TEST_KEY_SECRET);
        service = new RazorpayCheckoutServiceImpl(properties, gatewayClient, orderAndPaymentService, paymentRepository);
    }

    @Test
    void createOrderCallsGatewayAndReturnsOrderDetails() {
        when(gatewayClient.createOrder(50000L, "INR", "rcpt_100"))
                .thenReturn(new RazorpayGatewayClient.RazorpayOrderResult("order_Rzp123", 50000L, "INR", "rcpt_100"));

        RazorpayCreateOrderResponse response = service.createOrder(
                new RazorpayCreateOrderRequest(50000L, "inr", "rcpt_100", null)
        );

        assertEquals("order_Rzp123", response.orderId());
        assertEquals(50000L, response.amount());
        assertEquals("INR", response.currency());
        assertEquals(TEST_KEY_ID, response.keyId());
        verify(orderAndPaymentService, never()).initiatePayment(any(), anyString(), anyString());
    }

    @Test
    void createOrderWithLinkedOrderInitiatesInternalPayment() {
        UUID internalOrderId = UUID.randomUUID();
        when(gatewayClient.createOrder(25000L, "INR", "rcpt_linked"))
                .thenReturn(new RazorpayGatewayClient.RazorpayOrderResult("order_Linked1", 25000L, "INR", "rcpt_linked"));

        service.createOrder(new RazorpayCreateOrderRequest(25000L, null, "rcpt_linked", internalOrderId));

        verify(orderAndPaymentService).initiatePayment(internalOrderId, "RAZORPAY", "order_Linked1");
    }

    @Test
    void createOrderRejectsAmountBelowMinimum() {
        assertThrows(BusinessValidationException.class, () ->
                service.createOrder(new RazorpayCreateOrderRequest(99L, "INR", "rcpt_low", null))
        );
        verify(gatewayClient, never()).createOrder(any(Long.class), anyString(), anyString());
    }

    @Test
    void createOrderThrowsAuthExceptionWhenCredentialsMissing() {
        properties.setKeySecret("");
        assertThrows(PaymentGatewayAuthException.class, () ->
                service.createOrder(new RazorpayCreateOrderRequest(100L, "INR", "rcpt_1", null))
        );
    }

    @Test
    void verifyPaymentSucceedsOnValidHmacSignatureAndFulfillsLinkedPayment() throws Exception {
        String orderId = "order_TestVerify1";
        String paymentId = "pay_TestVerify1";
        String validSignature = Utils.getHash(orderId + "|" + paymentId, TEST_KEY_SECRET);

        Payment linkedPayment = Payment.builder()
                .id(UUID.randomUUID())
                .gatewayOrderId(orderId)
                .paymentStatus(PaymentStatus.INITIATED)
                .build();
        when(paymentRepository.findByGatewayOrderId(orderId)).thenReturn(Optional.of(linkedPayment));

        RazorpayVerifyPaymentResponse response = service.verifyPayment(
                new RazorpayVerifyPaymentRequest(orderId, paymentId, validSignature, "CARD")
        );

        assertTrue(response.verified());
        assertEquals("SUCCESS", response.status());
        assertEquals(orderId, response.razorpayOrderId());
        assertEquals(paymentId, response.razorpayPaymentId());
        verify(orderAndPaymentService).handlePaymentCallback(any(PaymentCallbackRequest.class));
    }

    @Test
    void verifyPaymentRejectsMismatchedSignatureAndDoesNotMarkPaid() {
        RazorpayVerifyPaymentRequest request = new RazorpayVerifyPaymentRequest(
                "order_TestVerify2",
                "pay_TestVerify2",
                "0000000000000000000000000000000000000000000000000000000000000000",
                null
        );

        assertThrows(BusinessValidationException.class, () -> service.verifyPayment(request));
        verify(orderAndPaymentService, never()).handlePaymentCallback(any());
        verify(paymentRepository, never()).findByGatewayOrderId(anyString());
    }
}
