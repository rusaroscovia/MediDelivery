package com.springboot.example.medidelivery.controller;

import com.springboot.example.medidelivery.dto.OrderDto;
import com.springboot.example.medidelivery.dto.OrderItemDto;
import com.springboot.example.medidelivery.model.Order;
import com.springboot.example.medidelivery.model.User;
import com.springboot.example.medidelivery.service.MedicineService;
import com.springboot.example.medidelivery.service.OrderService;
import com.springboot.example.medidelivery.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;
    private final MedicineService medicineService;

    @GetMapping("/new")
    public String newOrderForm(
            @RequestParam(required = false) Long medicineId,
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {

        User currentUser = userService.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("User not found"));

        model.addAttribute("user", currentUser);
        model.addAttribute("medicines", medicineService.findAllAvailable());
        model.addAttribute("selectedMedicineId", medicineId);
        model.addAttribute("orderDto", new OrderDto());
        return "orders/new";
    }

    @PostMapping("/place")
    public String placeOrder(
            @RequestParam List<Long> medicineIds,
            @RequestParam List<Integer> quantities,
            @RequestParam String deliveryAddress,
            @RequestParam String deliveryDistrict,
            @RequestParam String deliverySector,
            @RequestParam(required = false) String prescriptionNote,
            @RequestParam String paymentMethod,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        User currentUser = userService.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("User not found"));

        List<OrderItemDto> items = new ArrayList<>();
        for (int i = 0; i < medicineIds.size(); i++) {
            if (quantities.get(i) > 0) {
                items.add(OrderItemDto.builder()
                        .medicineId(medicineIds.get(i))
                        .quantity(quantities.get(i))
                        .build());
            }
        }

        if (items.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select at least one medicine.");
            return "redirect:/orders/new";
        }

        OrderDto orderDto = OrderDto.builder()
                .deliveryAddress(deliveryAddress)
                .deliveryDistrict(deliveryDistrict)
                .deliverySector(deliverySector)
                .prescriptionNote(prescriptionNote)
                .paymentMethod(paymentMethod)
                .items(items)
                .build();

        Order order = orderService.placeOrder(currentUser, orderDto);
        redirectAttributes.addFlashAttribute("successMessage", "Order placed successfully! Order #" + order.getOrderNumber());
        return "redirect:/orders/" + order.getId();
    }

    @GetMapping("/{id}")
    public String orderDetail(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {

        Order order = orderService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + id));

        model.addAttribute("order", order);
        return "orders/detail";
    }

    @GetMapping
    public String myOrders(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User currentUser = userService.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("User not found"));

        model.addAttribute("orders", orderService.findOrdersByCustomer(currentUser));
        return "orders/list";
    }
}
