package com.dualedge.career.service.impl;

import com.dualedge.career.config.RazorpayProperties;
import com.dualedge.career.dto.request.PaymentCallbackRequest;
import com.dualedge.career.dto.request.RazorpayCreateOrderRequest;
import com.dualedge.career.dto.request.RazorpayVerifyPaymentRequest;
import com.dualedge.career.dto.response.RazorpayConfigResponse;
import com.dualedge.career.dto.response.RazorpayCreateOrderResponse;
import com.dualedge.career.dto.response.RazorpayVerifyPaymentResponse;
import com.dualedge.career.entity.enums.PaymentStatus;
import com.dualedge.career.exception.BusinessValidationException;
import com.dualedge.career.exception.PaymentGatewayAuthException;
import com.dualedge.career.exception.PaymentGatewayException;
import com.dualedge.career.repository.PaymentRepository;
import com.dualedge.career.service.OrderAndPaymentService;
import com.dualedge.career.service.RazorpayCheckoutService;
import com.dualedge.career.service.RazorpayGatewayClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RazorpayCheckoutServiceImpl implements RazorpayCheckoutService {

    private static final long MIN_AMOUNT_PAISE = 100L;
    private static final String DEFAULT_CURRENCY = "INR";
    private static final String HMAC_SHA256 = "HmacSHA256";
    private static final String PAYMENT_GATEWAY_RAZORPAY = "RAZORPAY";

    private final RazorpayProperties razorpayProperties;
    private final RazorpayGatewayClient razorpayGatewayClient;
    private final OrderAndPaymentService orderAndPaymentService;
    private final PaymentRepository paymentRepository;

    @Override
    public RazorpayConfigResponse getCheckoutConfig() {
        if (razorpayProperties.getKeyId() == null || razorpayProperties.getKeyId().isBlank()) {
            throw new PaymentGatewayAuthException("Razorpay key ID is not configured");
        }
        return new RazorpayConfigResponse(razorpayProperties.getKeyId());
    }

    @Override
    @Transactional
    public RazorpayCreateOrderResponse createOrder(RazorpayCreateOrderRequest request) {
        if (!razorpayProperties.hasCredentials()) {
            throw new PaymentGatewayAuthException("Razorpay credentials are not configured");
        }
        if (request.amount() == null || request.amount() < MIN_AMOUNT_PAISE) {
            throw new BusinessValidationException("Minimum amount is 100 paise");
        }

        String currency = (request.currency() != null && !request.currency().isBlank())
                ? request.currency().trim().toUpperCase(Locale.ROOT)
                : DEFAULT_CURRENCY;

        String receipt = (request.receipt() != null && !request.receipt().isBlank())
                ? request.receipt().trim()
                : "rcpt_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);

        if (receipt.length() > 40) {
            receipt = receipt.substring(0, 40);
        }

        RazorpayGatewayClient.RazorpayOrderResult created =
                razorpayGatewayClient.createOrder(request.amount(), currency, receipt);

        if (request.orderId() != null) {
            orderAndPaymentService.initiatePayment(
                    request.orderId(),
                    PAYMENT_GATEWAY_RAZORPAY,
                    created.orderId()
            );
        }

        return new RazorpayCreateOrderResponse(
                created.orderId(),
                created.amount(),
                created.currency(),
                created.receipt(),
                razorpayProperties.getKeyId()
        );
    }

    @Override
    @Transactional
    public RazorpayVerifyPaymentResponse verifyPayment(RazorpayVerifyPaymentRequest request) {
        if (razorpayProperties.getKeySecret() == null || razorpayProperties.getKeySecret().isBlank()) {
            throw new PaymentGatewayAuthException("Razorpay key secret is not configured");
        }
        if (isBlank(request.razorpayOrderId())
                || isBlank(request.razorpayPaymentId())
                || isBlank(request.razorpaySignature())) {
            throw new BusinessValidationException(
                    "razorpay_order_id, razorpay_payment_id, and razorpay_signature are required"
            );
        }

        String payload = request.razorpayOrderId().trim() + "|" + request.razorpayPaymentId().trim();
        String expectedSignature = computeHmacSha256Hex(payload, razorpayProperties.getKeySecret());

        boolean signatureMatches = MessageDigest.isEqual(
                expectedSignature.getBytes(StandardCharsets.UTF_8),
                request.razorpaySignature().trim().toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8)
        );

        if (!signatureMatches) {
            throw new BusinessValidationException("Invalid Razorpay payment signature");
        }

        // Fulfill linked internal payment/order record when one was initiated for this Razorpay order.
        paymentRepository.findByGatewayOrderId(request.razorpayOrderId().trim()).ifPresent(payment ->
                orderAndPaymentService.handlePaymentCallback(new PaymentCallbackRequest(
                        request.razorpayOrderId().trim(),
                        request.razorpayPaymentId().trim(),
                        request.paymentMethod() != null ? request.paymentMethod() : PAYMENT_GATEWAY_RAZORPAY,
                        PaymentStatus.SUCCESS,
                        Map.of(
                                "razorpay_order_id", request.razorpayOrderId().trim(),
                                "razorpay_payment_id", request.razorpayPaymentId().trim(),
                                "razorpay_signature", request.razorpaySignature().trim()
                        )
                ))
        );

        return new RazorpayVerifyPaymentResponse(
                true,
                "SUCCESS",
                "Payment signature verified successfully",
                request.razorpayOrderId().trim(),
                request.razorpayPaymentId().trim()
        );
    }

    private String computeHmacSha256Hex(String payload, String secret) {
        try {
            Mac mac = Mac.getInstance(HMAC_SHA256);
            SecretKeySpec secretKey = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_SHA256);
            mac.init(secretKey);
            byte[] rawHmac = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(rawHmac);
        } catch (GeneralSecurityException ex) {
            throw new PaymentGatewayException("Failed to compute Razorpay signature", ex);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
