package com.springboot.example.medidelivery.controller;

import com.springboot.example.medidelivery.model.Order;
import com.springboot.example.medidelivery.model.OrderStatus;
import com.springboot.example.medidelivery.model.User;
import com.springboot.example.medidelivery.service.OrderService;
import com.springboot.example.medidelivery.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/delivery")
@RequiredArgsConstructor
public class DeliveryController {

    private final OrderService orderService;
    private final UserService userService;

    /**
     * Active deliveries dashboard for delivery agents.
     * Accessible at /delivery/active
     */
    @GetMapping("/active")
    public String activeDeliveries(
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {

        User agent = userService.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));

        List<Order> activeDeliveries = orderService.findOrdersByStatus(OrderStatus.OUT_FOR_DELIVERY);

        long completedToday = orderService.findOrdersByStatus(OrderStatus.DELIVERED).stream()
                .filter(o -> o.getDeliveryAgent() != null
                        && o.getDeliveryAgent().getId().equals(agent.getId()))
                .count();

        model.addAttribute("user", agent);
        model.addAttribute("activeDeliveries", activeDeliveries);
        model.addAttribute("completedToday", completedToday);
        return "dashboard/delivery";
    }

    /**
     * Mark an order as delivered.
     * Accessible at POST /delivery/complete/{id}
     */
    @PostMapping("/complete/{id}")
    public String markDelivered(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        orderService.updateOrderStatus(id, OrderStatus.DELIVERED);
        redirectAttributes.addFlashAttribute("successMessage", "Order marked as delivered.");
        return "redirect:/delivery/active";
    }
}
