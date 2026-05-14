package com.springboot.example.medidelivery.observer;

import com.springboot.example.medidelivery.model.Order;

public interface OrderStatusObserver {

    void onOrderStatusChanged(Order order);
}
