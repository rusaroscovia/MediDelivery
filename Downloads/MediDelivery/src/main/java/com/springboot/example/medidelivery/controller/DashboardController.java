package com.springboot.example.medidelivery.controller;

import com.springboot.example.medidelivery.model.Order;
import com.springboot.example.medidelivery.model.OrderStatus;
import com.springboot.example.medidelivery.model.Role;
import com.springboot.example.medidelivery.model.User;
import com.springboot.example.medidelivery.service.MedicineService;
import com.springboot.example.medidelivery.service.OrderService;
import com.springboot.example.medidelivery.service.PrescriptionService;
import com.springboot.example.medidelivery.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final OrderService orderService;
    private final PrescriptionService prescriptionService;
    private final UserService userService;
    private final MedicineService medicineService;

    private static final Set<OrderStatus> ACTIVE_STATUSES = Set.of(
            OrderStatus.PENDING,
            OrderStatus.CONFIRMED,
            OrderStatus.PREPARING
    );

    @GetMapping
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User currentUser = userService.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));

        model.addAttribute("user", currentUser);

        if (currentUser.getRole() == Role.ADMIN) {
            return buildAdminDashboard(model);
        }

        if (currentUser.getRole() == Role.DELIVERY_AGENT) {
            return "redirect:/delivery/active";
        }

        return buildCustomerDashboard(currentUser, model);
    }

    private String buildCustomerDashboard(User customer, Model model) {
        List<Order> orders = orderService.findOrdersByCustomer(customer);

        long activeOrderCount = orders.stream()
                .filter(o -> ACTIVE_STATUSES.contains(o.getStatus()))
                .count();

        model.addAttribute("orders", orders);
        model.addAttribute("prescriptions", prescriptionService.findByCustomer(customer));
        model.addAttribute("activeOrderCount", activeOrderCount);
        return "dashboard/customer";
    }

    private String buildAdminDashboard(Model model) {
        List<Order> allOrders = orderService.findAllOrders();

        long pendingCount = allOrders.stream()
                .filter(o -> o.getStatus() == OrderStatus.PENDING)
                .count();

        long deliveredCount = allOrders.stream()
                .filter(o -> o.getStatus() == OrderStatus.DELIVERED)
                .count();

        model.addAttribute("totalOrders", allOrders.size());
        model.addAttribute("pendingOrders", pendingCount);
        model.addAttribute("deliveredOrders", deliveredCount);
        model.addAttribute("totalMedicines", medicineService.findAll().size());
        model.addAttribute("totalCustomers", userService.findAllCustomers().size());
        model.addAttribute("unverifiedPrescriptions", prescriptionService.findUnverified().size());
        model.addAttribute("recentOrders", allOrders.stream().limit(6).toList());
        return "dashboard/admin";
    }

    private String buildDeliveryDashboard(User agent, Model model) {
        List<Order> myDeliveries = orderService.findOrdersByStatus(OrderStatus.OUT_FOR_DELIVERY);

        long completedToday = orderService.findOrdersByStatus(OrderStatus.DELIVERED).stream()
                .filter(o -> o.getDeliveryAgent() != null && o.getDeliveryAgent().getId().equals(agent.getId()))
                .count();

        model.addAttribute("activeDeliveries", myDeliveries);
        model.addAttribute("completedToday", completedToday);
        return "dashboard/delivery";
    }
}
