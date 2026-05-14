package com.springboot.example.medidelivery.observer;

import com.springboot.example.medidelivery.model.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class CustomerNotificationObserver implements OrderStatusObserver {

    private static final Logger logger = LoggerFactory.getLogger(CustomerNotificationObserver.class);

    @Override
    public void onOrderStatusChanged(Order order) {
        String customerEmail = order.getCustomer().getEmail();
        String orderNumber = order.getOrderNumber();
        String status = order.getStatus().name();

        logger.info("Notification sent to {} - Order {} status changed to {}", customerEmail, orderNumber, status);
    }
}
