package com.horizonenergy.backend.service;

import com.horizonenergy.backend.model.*;
import com.horizonenergy.backend.model.OrderRepository;
import com.horizonenergy.backend.model.OrderItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private OrderItemRepository orderItemRepository;
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private EmailService emailService;

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public List<Order> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    public Optional<Order> getOrderByTrackingNumber(String trackingNumber) {
        return orderRepository.findAll().stream()
                .filter(order -> trackingNumber.equals(order.getTrackingNumber()))
                .findFirst();
    }

    @Transactional
    public Order createOrder(Order order, List<OrderItem> orderItems) {
        // Set order details
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);
        order.setPaymentStatus("PENDING");
        order.setTrackingNumber(generateTrackingNumber());
        
        // Save order first
        Order savedOrder = orderRepository.save(order);
        
        // Save order items
        for (OrderItem item : orderItems) {
            item.setOrder(savedOrder);
            orderItemRepository.save(item);
        }
        
        // Send order confirmation email
        try {
            emailService.sendOrderConfirmationEmail(savedOrder);
        } catch (Exception e) {
            // Log error but don't fail the order creation
            System.err.println("Failed to send order confirmation email: " + e.getMessage());
        }
        
        return savedOrder;
    }

    @Transactional
    public Order updateOrderStatus(Long orderId, OrderStatus newStatus) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            order.setStatus(newStatus);
            order.setUpdatedAt(LocalDateTime.now());
            
            // Send status update email
            try {
                emailService.sendOrderStatusUpdateEmail(order);
            } catch (Exception e) {
                System.err.println("Failed to send status update email: " + e.getMessage());
            }
            
            return orderRepository.save(order);
        }
        throw new RuntimeException("Order not found with id: " + orderId);
    }

    @Transactional
    public Order updatePaymentStatus(Long orderId, String paymentStatus, String transactionId) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            order.setPaymentStatus(paymentStatus);
            order.setPaymentTransactionId(transactionId);
            order.setUpdatedAt(LocalDateTime.now());
            
            if ("COMPLETED".equals(paymentStatus)) {
                order.setStatus(OrderStatus.CONFIRMED);
            }
            
            return orderRepository.save(order);
        }
        throw new RuntimeException("Order not found with id: " + orderId);
    }

    public Order addTrackingNumber(Long orderId, String trackingNumber) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            order.setTrackingNumber(trackingNumber);
            order.setUpdatedAt(LocalDateTime.now());
            return orderRepository.save(order);
        }
        throw new RuntimeException("Order not found with id: " + orderId);
    }

    private String generateTrackingNumber() {
        return "HORIZOP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public BigDecimal calculateShippingCost(ShippingType shippingType, BigDecimal orderTotal) {
        // Mock shipping calculation
        if (shippingType == ShippingType.EXPRESS) {
            return orderTotal.compareTo(new BigDecimal("500")) > 0 ? 
                   new BigDecimal("25.00") : new BigDecimal("35.00");
        } else {
            return orderTotal.compareTo(new BigDecimal("500")) > 0 ? 
                   new BigDecimal("0.00") : new BigDecimal("15.00");
        }
    }

    public boolean validateOrder(Order order, List<OrderItem> orderItems) {
        // Validate order items
        for (OrderItem item : orderItems) {
            if (!productService.isProductAvailableForPurchase(item.getProduct().getId())) {
                return false;
            }
        }
        
        // Validate shipping address
        if (order.getShippingAddress() == null || order.getShippingAddress().trim().isEmpty()) {
            return false;
        }
        
        return true;
    }
} 