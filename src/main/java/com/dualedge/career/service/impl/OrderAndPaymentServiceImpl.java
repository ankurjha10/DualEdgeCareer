package com.dualedge.career.service.impl;

import com.dualedge.career.dto.request.CreateOrderItemRequest;
import com.dualedge.career.dto.request.CreateOrderRequest;
import com.dualedge.career.dto.request.PaymentCallbackRequest;
import com.dualedge.career.entity.CounsellingCase;
import com.dualedge.career.entity.CounsellingService;
import com.dualedge.career.entity.MockTest;
import com.dualedge.career.entity.Order;
import com.dualedge.career.entity.OrderItem;
import com.dualedge.career.entity.Payment;
import com.dualedge.career.entity.Product;
import com.dualedge.career.entity.ProductAccess;
import com.dualedge.career.entity.StudentApplication;
import com.dualedge.career.entity.Users;
import com.dualedge.career.entity.enums.ApplicationStatus;
import com.dualedge.career.entity.enums.CounsellingStatus;
import com.dualedge.career.entity.enums.NotificationType;
import com.dualedge.career.entity.enums.OrderItemType;
import com.dualedge.career.entity.enums.OrderStatus;
import com.dualedge.career.entity.enums.PaymentStatus;
import com.dualedge.career.exception.BusinessValidationException;
import com.dualedge.career.exception.ResourceNotFoundException;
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
import com.dualedge.career.service.OrderAndPaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderAndPaymentServiceImpl implements OrderAndPaymentService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;
    private final ProductAccessRepository productAccessRepository;
    private final ProductRepository productRepository;
    private final StudentApplicationRepository studentApplicationRepository;
    private final CounsellingCaseRepository counsellingCaseRepository;
    private final MockTestRepository mockTestRepository;
    private final UsersRepository usersRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public Order createOrder(CreateOrderRequest request) {
        Users user = usersRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + request.userId()));

        BigDecimal discount = request.discountAmount() != null ? request.discountAmount() : BigDecimal.ZERO;
        if (discount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessValidationException("Discount amount cannot be negative");
        }

        Order order = Order.builder()
                .orderNumber(generateOrderNumber())
                .user(user)
                .subtotalAmount(BigDecimal.ZERO)
                .discountAmount(discount)
                .gstAmount(BigDecimal.ZERO)
                .totalAmount(BigDecimal.ZERO)
                .orderStatus(OrderStatus.CREATED)
                .build();

        Order savedOrder = orderRepository.save(order);

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal totalGst = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (CreateOrderItemRequest itemRequest : request.items()) {
            ResolvedOrderLine line = resolveOrderLine(savedOrder, itemRequest);
            orderItems.add(line.orderItem());
            subtotal = subtotal.add(line.orderItem().getTotalPrice());
            totalGst = totalGst.add(line.gstAmount());
        }

        if (discount.compareTo(subtotal) > 0) {
            throw new BusinessValidationException("Discount amount cannot exceed subtotal");
        }

        BigDecimal totalAmount = subtotal.subtract(discount).add(totalGst);

        savedOrder.setSubtotalAmount(subtotal);
        savedOrder.setGstAmount(totalGst);
        savedOrder.setTotalAmount(totalAmount);
        savedOrder.setOrderStatus(OrderStatus.PENDING_PAYMENT);

        orderItemRepository.saveAll(orderItems);
        return orderRepository.save(savedOrder);
    }

    @Override
    public Order getOrderById(UUID orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
    }

    @Override
    public List<Order> getOrdersByUser(UUID userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    public List<OrderItem> getOrderItems(UUID orderId) {
        return orderItemRepository.findByOrderId(orderId);
    }

    @Override
    @Transactional
    public Payment initiatePayment(UUID orderId, String paymentGateway, String gatewayOrderId) {
        Order order = getOrderById(orderId);
        if (order.getOrderStatus() == OrderStatus.PAID) {
            throw new BusinessValidationException("Order is already paid: " + order.getOrderNumber());
        }

        String resolvedGatewayOrderId = (gatewayOrderId != null && !gatewayOrderId.isBlank())
                ? gatewayOrderId
                : "GW-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();

        Payment payment = Payment.builder()
                .order(order)
                .paymentGateway(paymentGateway)
                .gatewayOrderId(resolvedGatewayOrderId)
                .amount(order.getTotalAmount())
                .currency("INR")
                .paymentStatus(PaymentStatus.INITIATED)
                .build();

        return paymentRepository.save(payment);
    }

    @Override
    @Transactional
    public Payment handlePaymentCallback(PaymentCallbackRequest callback) {
        Payment payment = paymentRepository.findByGatewayOrderId(callback.gatewayOrderId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment not found for gateway order: " + callback.gatewayOrderId()
                ));

        if (payment.getPaymentStatus() == PaymentStatus.SUCCESS
                && callback.paymentStatus() == PaymentStatus.SUCCESS) {
            return payment;
        }

        payment.setTransactionId(callback.transactionId());
        payment.setPaymentMethod(callback.paymentMethod());
        payment.setPaymentStatus(callback.paymentStatus());
        payment.setGatewayResponse(callback.gatewayResponse());

        Order order = payment.getOrder();

        if (callback.paymentStatus() == PaymentStatus.SUCCESS) {
            payment.setPaidAt(Instant.now());
            order.setOrderStatus(OrderStatus.PAID);
            orderRepository.save(order);
            fulfillOrder(order);
        } else if (callback.paymentStatus() == PaymentStatus.FAILED) {
            order.setOrderStatus(OrderStatus.FAILED);
            orderRepository.save(order);
        } else if (callback.paymentStatus() == PaymentStatus.REFUNDED) {
            order.setOrderStatus(OrderStatus.REFUNDED);
            orderRepository.save(order);
            revokeProductAccessForOrder(order);
        }

        return paymentRepository.save(payment);
    }

    private ResolvedOrderLine resolveOrderLine(Order order, CreateOrderItemRequest itemRequest) {
        return switch (itemRequest.itemType()) {
            case PRODUCT -> resolveProductLine(order, itemRequest);
            case APPLICATION_SERVICE -> resolveApplicationLine(order, itemRequest);
            case COUNSELLING_SERVICE -> resolveCounsellingLine(order, itemRequest);
            case MOCK_TEST -> resolveMockTestLine(order, itemRequest);
        };
    }

    private ResolvedOrderLine resolveProductLine(Order order, CreateOrderItemRequest itemRequest) {
        UUID productId = itemRequest.productId() != null ? itemRequest.productId() : itemRequest.referenceId();
        if (productId == null) {
            throw new BusinessValidationException("productId is required for PRODUCT order item");
        }
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));
        if (!Boolean.TRUE.equals(product.getIsActive())) {
            throw new BusinessValidationException("Product is inactive: " + product.getName());
        }

        BigDecimal unitPrice = product.getDiscountedPrice() != null
                ? product.getDiscountedPrice()
                : product.getPrice();
        BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(itemRequest.quantity()));
        BigDecimal gstAmount = calculateGst(lineTotal, product.getGstPercentage());

        OrderItem orderItem = OrderItem.builder()
                .order(order)
                .itemType(OrderItemType.PRODUCT)
                .product(product)
                .referenceId(product.getId())
                .itemName(product.getName())
                .quantity(itemRequest.quantity())
                .unitPrice(unitPrice)
                .totalPrice(lineTotal)
                .build();

        return new ResolvedOrderLine(orderItem, gstAmount);
    }

    private ResolvedOrderLine resolveApplicationLine(Order order, CreateOrderItemRequest itemRequest) {
        if (itemRequest.referenceId() == null) {
            throw new BusinessValidationException("referenceId (studentApplicationId) is required");
        }
        StudentApplication application = studentApplicationRepository.findById(itemRequest.referenceId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Student application not found: " + itemRequest.referenceId()
                ));
        application.setOrder(order);
        studentApplicationRepository.save(application);

        OrderItem orderItem = OrderItem.builder()
                .order(order)
                .itemType(OrderItemType.APPLICATION_SERVICE)
                .referenceId(application.getId())
                .itemName(application.getApplicationService().getName())
                .quantity(1)
                .unitPrice(application.getServiceFee())
                .totalPrice(application.getServiceFee())
                .build();

        return new ResolvedOrderLine(orderItem, application.getGstAmount());
    }

    private ResolvedOrderLine resolveCounsellingLine(Order order, CreateOrderItemRequest itemRequest) {
        if (itemRequest.referenceId() == null) {
            throw new BusinessValidationException("referenceId (counsellingCaseId) is required");
        }
        CounsellingCase counsellingCase = counsellingCaseRepository.findById(itemRequest.referenceId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Counselling case not found: " + itemRequest.referenceId()
                ));
        counsellingCase.setOrder(order);
        counsellingCaseRepository.save(counsellingCase);

        CounsellingService service = counsellingCase.getCounsellingService();
        BigDecimal fee = service.getServiceFee();
        BigDecimal gstAmount = calculateGst(fee, service.getGstPercentage());

        OrderItem orderItem = OrderItem.builder()
                .order(order)
                .itemType(OrderItemType.COUNSELLING_SERVICE)
                .referenceId(counsellingCase.getId())
                .itemName(service.getName())
                .quantity(1)
                .unitPrice(fee)
                .totalPrice(fee)
                .build();

        return new ResolvedOrderLine(orderItem, gstAmount);
    }

    private ResolvedOrderLine resolveMockTestLine(Order order, CreateOrderItemRequest itemRequest) {
        if (itemRequest.referenceId() == null) {
            throw new BusinessValidationException("referenceId (mockTestId) is required");
        }
        MockTest mockTest = mockTestRepository.findById(itemRequest.referenceId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "MockTest not found: " + itemRequest.referenceId()
                ));
        if (!Boolean.TRUE.equals(mockTest.getIsPaid()) || mockTest.getPrice() == null) {
            throw new BusinessValidationException("Mock test is not configured as a paid item");
        }

        OrderItem orderItem = OrderItem.builder()
                .order(order)
                .itemType(OrderItemType.MOCK_TEST)
                .referenceId(mockTest.getId())
                .itemName(mockTest.getTitle())
                .quantity(1)
                .unitPrice(mockTest.getPrice())
                .totalPrice(mockTest.getPrice())
                .build();

        return new ResolvedOrderLine(orderItem, BigDecimal.ZERO);
    }

    private void fulfillOrder(Order order) {
        List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
        Instant now = Instant.now();

        for (OrderItem item : items) {
            if (item.getItemType() == OrderItemType.PRODUCT && item.getProduct() != null) {
                ProductAccess access = productAccessRepository
                        .findByUserIdAndProductId(order.getUser().getId(), item.getProduct().getId())
                        .orElseGet(() -> ProductAccess.builder()
                                .user(order.getUser())
                                .product(item.getProduct())
                                .build());
                access.setOrderItem(item);
                access.setIsActive(true);
                access.setAccessGrantedAt(now);
                productAccessRepository.save(access);
            } else if (item.getItemType() == OrderItemType.APPLICATION_SERVICE && item.getReferenceId() != null) {
                studentApplicationRepository.findById(item.getReferenceId()).ifPresent(app -> {
                    if (app.getStatus() == ApplicationStatus.PENDING_PAYMENT) {
                        app.setStatus(ApplicationStatus.SUBMITTED);
                        app.setSubmittedAt(now);
                        studentApplicationRepository.save(app);
                    }
                });
            } else if (item.getItemType() == OrderItemType.COUNSELLING_SERVICE && item.getReferenceId() != null) {
                counsellingCaseRepository.findById(item.getReferenceId()).ifPresent(cCase -> {
                    if (cCase.getStatus() == CounsellingStatus.PENDING_PAYMENT) {
                        cCase.setStatus(CounsellingStatus.OPEN);
                        counsellingCaseRepository.save(cCase);
                    }
                });
            }
        }

        notificationService.sendNotification(
                order.getUser().getId(),
                "Payment Successful",
                "Payment received for order " + order.getOrderNumber(),
                NotificationType.PAYMENT,
                "ORDER",
                order.getId()
        );
    }

    private void revokeProductAccessForOrder(Order order) {
        List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
        for (OrderItem item : items) {
            if (item.getProduct() != null) {
                productAccessRepository
                        .findByUserIdAndProductId(order.getUser().getId(), item.getProduct().getId())
                        .ifPresent(access -> {
                            access.setIsActive(false);
                            productAccessRepository.save(access);
                        });
            }
        }
    }

    private BigDecimal calculateGst(BigDecimal amount, BigDecimal gstPercentage) {
        if (gstPercentage == null || gstPercentage.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return amount.multiply(gstPercentage).divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }

    private String generateOrderNumber() {
        return "DEC-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }

    private record ResolvedOrderLine(OrderItem orderItem, BigDecimal gstAmount) {
    }
}
