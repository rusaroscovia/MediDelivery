package com.springboot.example.medidelivery.service;

import com.springboot.example.medidelivery.dto.OrderDto;
import com.springboot.example.medidelivery.dto.OrderItemDto;
import com.springboot.example.medidelivery.model.*;
import com.springboot.example.medidelivery.observer.OrderStatusNotifier;
import com.springboot.example.medidelivery.repository.MedicineRepository;
import com.springboot.example.medidelivery.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final MedicineRepository medicineRepository;
    private final OrderStatusNotifier orderStatusNotifier;

    public Order placeOrder(User customer, OrderDto orderDto) {
        List<OrderItem> orderItems = buildOrderItems(orderDto.getItems());
        BigDecimal totalAmount = calculateTotal(orderItems);
        BigDecimal deliveryFee = calculateDeliveryFee(orderDto.getDeliveryDistrict());

        Order order = Order.builder()
                .orderNumber(generateOrderNumber())
                .customer(customer)
                .deliveryAddress(orderDto.getDeliveryAddress())
                .deliveryDistrict(orderDto.getDeliveryDistrict())
                .deliverySector(orderDto.getDeliverySector())
                .prescriptionNote(orderDto.getPrescriptionNote())
                .paymentMethod(orderDto.getPaymentMethod())
                .totalAmount(totalAmount)
                .deliveryFee(deliveryFee)
                .estimatedDeliveryTime(LocalDateTime.now().plusHours(2))
                .build();

        for (OrderItem item : orderItems) {
            item.setOrder(order);
        }
        order.setItems(orderItems);

        Order savedOrder = orderRepository.save(order);
        orderStatusNotifier.notifyObservers(savedOrder);
        return savedOrder;
    }

    public Order updateOrderStatus(Long orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        order.setStatus(newStatus);
        Order updatedOrder = orderRepository.save(order);
        orderStatusNotifier.notifyObservers(updatedOrder);
        return updatedOrder;
    }

    public List<Order> findOrdersByCustomer(User customer) {
        return orderRepository.findByCustomerOrderByCreatedAtDesc(customer);
    }

    public List<Order> findAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Order> findOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    public Optional<Order> findById(Long id) {
        return orderRepository.findByIdWithItems(id);
    }

    public Order assignDeliveryAgent(Long orderId, User agent) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        order.setDeliveryAgent(agent);
        order.setStatus(OrderStatus.OUT_FOR_DELIVERY);
        return orderRepository.save(order);
    }

    private List<OrderItem> buildOrderItems(List<OrderItemDto> itemDtos) {
        List<OrderItem> items = new ArrayList<>();
        for (OrderItemDto dto : itemDtos) {
            Medicine medicine = medicineRepository.findById(dto.getMedicineId())
                    .orElseThrow(() -> new IllegalArgumentException("Medicine not found: " + dto.getMedicineId()));

            BigDecimal subtotal = medicine.getPrice().multiply(BigDecimal.valueOf(dto.getQuantity()));

            OrderItem item = OrderItem.builder()
                    .medicine(medicine)
                    .quantity(dto.getQuantity())
                    .unitPrice(medicine.getPrice())
                    .subtotal(subtotal)
                    .build();

            items.add(item);
        }
        return items;
    }

    private BigDecimal calculateTotal(List<OrderItem> items) {
        return items.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateDeliveryFee(String district) {
        if (district == null) return BigDecimal.valueOf(500);
        return switch (district.toLowerCase()) {
            case "kigali" -> BigDecimal.valueOf(500);
            case "gasabo", "kicukiro", "nyarugenge" -> BigDecimal.valueOf(500);
            default -> BigDecimal.valueOf(1500);
        };
    }

    private String generateOrderNumber() {
        return "GL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
