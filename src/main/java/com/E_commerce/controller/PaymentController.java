package com.E_commerce.controller;

import com.E_commerce.model.*;
import com.E_commerce.service.*;
import com.E_commerce.model.*;
import com.E_commerce.response.ApiResponse;
import com.E_commerce.response.PaymentLinkResponse;
import com.E_commerce.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/api/payment")
public class PaymentController {

    private final PaymentService paymentService;
    private final UserService userService;
    private final SellerService sellerService;
    private final OrderService orderService;
    private final SellerReportService sellerReportService;
    private final TransactionService transactionService;


    @GetMapping("/{paymentId}")
    public ResponseEntity<ApiResponse> paymentSuccessHandler(
            @PathVariable String paymentId,
            @RequestParam String paymentLinkId,
            @RequestHeader("Authorization")String jwt
    ) throws Exception{
        User user = userService.findUserByJwtToken(jwt);

        PaymentLinkResponse paymentLinkResponse;

        PaymentOrder paymentOrder = paymentService.getPaymentOrderByPaymentId(paymentLinkId);

        if(paymentOrder.getUser() == null || !paymentOrder.getUser().getId().equals(user.getId())){
            throw new Exception("You don't have access to this payment order");
        }

        boolean paymentSuccess = paymentService.proceedPaymentOrder(paymentOrder,
                paymentId,
                paymentLinkId
        );
        if (paymentSuccess){
            for(Order order : paymentOrder.getOrders()){
                transactionService.createTransaction(order);
                Seller seller = sellerService.getSellerById(order.getSellerId());
                SellerReport report = sellerReportService.getSellerReport(seller);
                report.setTotalOrders(report.getTotalOrders() + 1);
                report.setTotalEarnings(report.getTotalEarnings()+ order.getTotalSellingPrice());
                report.setTotalSales(report.getTotalSales()+order.getOrderItems().size());
                sellerReportService.updateSellerReport(report);
            }
        }
        ApiResponse res = new ApiResponse();
        if(paymentSuccess){
            res.setMessage("Payment Successful");
            res.setStatus(true);
            return new ResponseEntity<>(res, HttpStatus.CREATED);
        }
        res.setMessage("Payment Failed");
        res.setStatus(false);
        return new ResponseEntity<>(res, HttpStatus.BAD_REQUEST);

    }
}
