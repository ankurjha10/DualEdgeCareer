package com.dualedge.career.service.impl;

import com.dualedge.career.dto.request.PaymentCallbackRequest;
import com.dualedge.career.entity.Order;
import com.dualedge.career.entity.OrderItem;
import com.dualedge.career.entity.Payment;
import com.dualedge.career.entity.Product;
import com.dualedge.career.entity.ProductAccess;
import com.dualedge.career.entity.StudentApplication;
import com.dualedge.career.entity.Users;
import com.dualedge.career.entity.enums.ApplicationStatus;
import com.dualedge.career.entity.enums.NotificationType;
import com.dualedge.career.entity.enums.OrderItemType;
import com.dualedge.career.entity.enums.OrderStatus;
import com.dualedge.career.entity.enums.PaymentStatus;
import com.dualedge.career.repository.CounsellingCaseRepository;
import com.dualedge.career.repository.MockTestRepository;
import com.dualedge.career.repository.OrderItemRepository;
import com.dualedge.career.repository.OrderRepository;
import com.dualedge.career.repository.PaymentRepository;
import com.dualedge.career.repository.ProductAccessRepository;
import com.dualedge.career.repository.ProductRepository;
import com.dualedge.career.repository.StudentApplicationRepository;
import com.dualedge.career.repository.UsersRepository;
import com.dualedge.career.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderAndPaymentServiceImplTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private OrderItemRepository orderItemRepository;
    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private ProductAccessRepository productAccessRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private StudentApplicationRepository studentApplicationRepository;
    @Mock
    private CounsellingCaseRepository counsellingCaseRepository;
    @Mock
    private MockTestRepository mockTestRepository;
    @Mock
    private UsersRepository usersRepository;
    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private OrderAndPaymentServiceImpl orderAndPaymentService;

    @Test
    void handlePaymentCallbackSuccessGrantsProductAccessAndUpdatesLinkedApplication() {
        UUID userId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        UUID applicationId = UUID.randomUUID();

        Users user = Users.builder().id(userId).build();
        Order order = Order.builder()
                .id(orderId)
                .orderNumber("DEC-123456789012")
                .user(user)
                .totalAmount(BigDecimal.valueOf(1000))
                .orderStatus(OrderStatus.PENDING_PAYMENT)
                .build();
        Payment payment = Payment.builder()
                .id(UUID.randomUUID())
                .order(order)
                .gatewayOrderId("GW-ORDER-1")
                .paymentStatus(PaymentStatus.INITIATED)
                .build();
        Product product = Product.builder().id(productId).name("Physics Notes").build();
        OrderItem productItem = OrderItem.builder()
                .id(UUID.randomUUID())
                .order(order)
                .itemType(OrderItemType.PRODUCT)
                .product(product)
                .build();
        OrderItem appItem = OrderItem.builder()
                .id(UUID.randomUUID())
                .order(order)
                .itemType(OrderItemType.APPLICATION_SERVICE)
                .referenceId(applicationId)
                .build();
        StudentApplication application = StudentApplication.builder()
                .id(applicationId)
                .status(ApplicationStatus.PENDING_PAYMENT)
                .build();

        when(paymentRepository.findByGatewayOrderId("GW-ORDER-1")).thenReturn(Optional.of(payment));
        when(orderItemRepository.findByOrderId(orderId)).thenReturn(List.of(productItem, appItem));
        when(productAccessRepository.findByUserIdAndProductId(userId, productId)).thenReturn(Optional.empty());
        when(studentApplicationRepository.findById(applicationId)).thenReturn(Optional.of(application));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        Payment updated = orderAndPaymentService.handlePaymentCallback(new PaymentCallbackRequest(
                "GW-ORDER-1",
                "TXN-999",
                "UPI",
                PaymentStatus.SUCCESS,
                Map.of("status", "captured")
        ));

        assertEquals(PaymentStatus.SUCCESS, updated.getPaymentStatus());
        assertEquals(OrderStatus.PAID, order.getOrderStatus());
        assertEquals(ApplicationStatus.SUBMITTED, application.getStatus());
        assertNotNull(updated.getPaidAt());
        verify(productAccessRepository).save(any(ProductAccess.class));
        verify(studentApplicationRepository).save(application);
        verify(notificationService).sendNotification(
                eq(userId),
                eq("Payment Successful"),
                any(String.class),
                eq(NotificationType.PAYMENT),
                eq("ORDER"),
                eq(orderId)
        );
    }

    @Test
    void handlePaymentCallbackSuccessIsIdempotent() {
        Payment existingSuccess = Payment.builder()
                .id(UUID.randomUUID())
                .gatewayOrderId("GW-ORDER-2")
                .paymentStatus(PaymentStatus.SUCCESS)
                .build();

        when(paymentRepository.findByGatewayOrderId("GW-ORDER-2")).thenReturn(Optional.of(existingSuccess));

        Payment result = orderAndPaymentService.handlePaymentCallback(new PaymentCallbackRequest(
                "GW-ORDER-2",
                "TXN-111",
                "CARD",
                PaymentStatus.SUCCESS,
                Map.of()
        ));

        assertEquals(PaymentStatus.SUCCESS, result.getPaymentStatus());
        verify(paymentRepository, never()).save(any());
        verify(productAccessRepository, never()).save(any());
    }
}
