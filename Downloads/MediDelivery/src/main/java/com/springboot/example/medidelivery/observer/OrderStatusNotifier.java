package com.springboot.example.medidelivery.observer;

import com.springboot.example.medidelivery.model.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class OrderStatusNotifier {

    private final List<OrderStatusObserver> observers = new ArrayList<>();

    public void registerObserver(OrderStatusObserver observer) {
        observers.add(observer);
    }

    public void notifyObservers(Order order) {
        for (OrderStatusObserver observer : observers) {
            observer.onOrderStatusChanged(order);
        }
    }
}
