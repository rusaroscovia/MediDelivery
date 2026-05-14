package com.springboot.example.medidelivery.config;

import com.springboot.example.medidelivery.observer.CustomerNotificationObserver;
import com.springboot.example.medidelivery.observer.OrderStatusNotifier;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class ObserverConfig {

    private final OrderStatusNotifier orderStatusNotifier;
    private final CustomerNotificationObserver customerNotificationObserver;

    @Bean
    public ApplicationRunner registerObservers() {
        return args -> orderStatusNotifier.registerObserver(customerNotificationObserver);
    }
}
