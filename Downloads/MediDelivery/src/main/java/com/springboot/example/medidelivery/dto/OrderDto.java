package com.springboot.example.medidelivery.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDto {

    private String deliveryAddress;

    private String deliveryDistrict;

    private String deliverySector;

    private String prescriptionNote;

    private String paymentMethod;

    @Builder.Default
    private List<OrderItemDto> items = new ArrayList<>();
}
