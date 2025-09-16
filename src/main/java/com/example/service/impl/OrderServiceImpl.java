package com.example.service.impl;

import com.example.dto.OrderRequest;
import com.example.dto.OrderResponse;
import com.example.entity.Order;
import com.example.entity.Payment;
import com.example.exception.PaymentException;
import com.example.repository.OrderRepository;
import com.example.repository.PaymentRepository;
import com.example.service.OrderService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
@Service
public class OrderServiceImpl implements OrderService {
    private OrderRepository orderRepository;
    private PaymentRepository paymentRepository;
    @Autowired
    public OrderServiceImpl(OrderRepository orderRepository, PaymentRepository paymentRepository) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
    }
    @Override
    //@Transactional(rollbackFor = PaymentException.class)
    @Transactional
    public OrderResponse placeOrder(OrderRequest orderRequest) {
//its saving order details and payment details so if payment fails order must be rolled back!!!!
        Order order = orderRequest.getOrder();
        order.setStatus("INPROGRESS");
        order.setOrderName(UUID.randomUUID().toString());
        orderRepository.save(order);

        Payment payment = orderRequest.getPayment();

        //logic 2 fail the payment and transaction only DEBIT card is allowed....
        if(!payment.getType().equals("DEBIT")){
            throw new PaymentException("Payment card type do not support");
        }

        payment.setOrderId(order.getId());
        paymentRepository.save(payment);

        OrderResponse orderResponse = new OrderResponse();
        orderResponse.setOrderName(order.getOrderName());
        orderResponse.setStatus(order.getStatus());
        orderResponse.setMessage("SUCCESS");
        return orderResponse;
    }
}
