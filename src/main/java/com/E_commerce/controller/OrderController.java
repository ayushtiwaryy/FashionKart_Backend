package com.E_commerce.controller;

import com.E_commerce.domain.PaymentMethod;
import com.E_commerce.model.Address;
import com.E_commerce.model.Cart;
import com.E_commerce.model.Order;
import com.E_commerce.model.OrderItem;
import com.E_commerce.model.PaymentOrder;
import com.E_commerce.model.Seller;
import com.E_commerce.model.SellerReport;
import com.E_commerce.model.User;
import com.E_commerce.repository.PaymentOrderRepository;
import com.E_commerce.response.PaymentLinkResponse;
import com.E_commerce.service.CartService;
import com.E_commerce.service.OrderService;
import com.E_commerce.service.PaymentService;
import com.E_commerce.service.SellerReportService;
import com.E_commerce.service.SellerService;
import com.E_commerce.service.UserService;
import com.razorpay.PaymentLink;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;
    private final CartService cartService;
    private final PaymentService paymentService;
    private final PaymentOrderRepository paymentOrderRepository;
    private final SellerReportService sellerReportService;
    private final SellerService sellerService;

    // ================= CREATE ORDER =================

    @PostMapping
    public ResponseEntity<PaymentLinkResponse> createOrderHandler(
            @RequestBody Address shippingAddress,
            @RequestParam PaymentMethod paymentMethod,
            @RequestHeader("Authorization") String jwt)
            throws Exception {

        User user = userService.findUserByJwtToken(jwt);

        Cart cart = cartService.findUserCart(user);

        Set<Order> orders = orderService.createOrder(
                user,
                shippingAddress,
                cart
        );

        PaymentOrder paymentOrder = paymentService.createOrder(
                user,
                orders
        );

        PaymentLinkResponse res = new PaymentLinkResponse();

        // Razorpay Payment
        if (paymentMethod.equals(PaymentMethod.RAZORPAY)) {

            PaymentLink payment =
                    paymentService.createRazorPayPaymentLink(
                            user,
                            paymentOrder.getAmount(),
                            paymentOrder.getId()
                    );

            String paymentUrl = payment.get("short_url");
            String paymentUrlId = payment.get("id");

            res.setPayment_link_url(paymentUrl);

            paymentOrder.setPaymentLinkId(paymentUrlId);

            paymentOrderRepository.save(paymentOrder);

        } else {

            // Stripe Payment
            String paymentUrl =
                    paymentService.createStripePaymentLink(
                            user,
                            paymentOrder.getAmount(),
                            paymentOrder.getId()
                    );

            res.setPayment_link_url(paymentUrl);
        }

        return new ResponseEntity<>(
                res,
                HttpStatus.OK
        );
    }


    // ================= USER ORDER HISTORY =================

    @GetMapping
    public ResponseEntity<List<Order>> userOrderHistoryHandler(
            @RequestHeader("Authorization") String jwt)
            throws Exception {

        User user = userService.findUserByJwtToken(jwt);

        List<Order> orders =
                orderService.userOrderHistory(user.getId());

        return new ResponseEntity<>(
                orders,
                HttpStatus.OK
        );
    }


    // ================= GET ORDER ITEM =================

    @GetMapping("/item/{orderItemId}")
    public ResponseEntity<OrderItem> getOrderItemById(
            @PathVariable Long orderItemId,
            @RequestHeader("Authorization") String jwt)
            throws Exception {

        // Validate user
        userService.findUserByJwtToken(jwt);

        OrderItem orderItem =
                orderService.getOrderItemById(orderItemId);

        return new ResponseEntity<>(
                orderItem,
                HttpStatus.ACCEPTED
        );
    }


    // ================= CANCEL ORDER =================

    @GetMapping("/{orderId}/cancel")
    public ResponseEntity<Order> cancelOrder(
            @PathVariable Long orderId,
            @RequestHeader("Authorization") String jwt)
            throws Exception {

        // Find logged-in user
        User user =
                userService.findUserByJwtToken(jwt);

        // Cancel order
        Order order =
                orderService.cancelOrder(
                        orderId,
                        user
                );

        // Find seller of the order
        Seller seller =
                sellerService.getSellerById(
                        order.getSellerId()
                );

        // Get seller report
        SellerReport report =
                sellerReportService.getSellerReport(
                        seller
                );

        // Increment cancelled orders
        report.setCancelOrders(
                report.getCancelOrders() + 1
        );

        // Add cancelled order amount to total refunds
        report.setTotalRefunds(
                report.getTotalRefunds()
                        + order.getTotalSellingPrice()
        );

        // Save/update seller report
        sellerReportService.updateSellerReport(
                report
        );

        return ResponseEntity.ok(order);
    }
}