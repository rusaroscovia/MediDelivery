package com.springboot.example.medidelivery.controller;

import com.springboot.example.medidelivery.model.*;
import com.springboot.example.medidelivery.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final MedicineService medicineService;
    private final OrderService orderService;
    private final UserService userService;
    private final PrescriptionService prescriptionService;

    @GetMapping
    public String adminDashboard(Model model) {
        model.addAttribute("totalOrders", orderService.findAllOrders().size());
        model.addAttribute("pendingOrders", orderService.findOrdersByStatus(OrderStatus.PENDING).size());
        model.addAttribute("totalMedicines", medicineService.findAll().size());
        model.addAttribute("totalCustomers", userService.findAllCustomers().size());
        model.addAttribute("recentOrders", orderService.findAllOrders().stream().limit(5).toList());
        return "admin/dashboard";
    }

    @GetMapping("/medicines")
    public String manageMedicines(Model model) {
        model.addAttribute("medicines", medicineService.findAll());
        model.addAttribute("categories", MedicineCategory.values());
        return "admin/medicines";
    }

    @GetMapping("/medicines/new")
    public String newMedicineForm(Model model) {
        model.addAttribute("medicine", new Medicine());
        model.addAttribute("categories", MedicineCategory.values());
        return "admin/medicine-form";
    }

    @PostMapping("/medicines/save")
    public String saveMedicine(
            @RequestParam(required = false) Long id,
            @RequestParam String name,
            @RequestParam String genericName,
            @RequestParam String doctorDescription,
            @RequestParam String usageInstructions,
            @RequestParam(required = false) String sideEffects,
            @RequestParam(required = false) String contraindications,
            @RequestParam String manufacturer,
            @RequestParam String dosageForm,
            @RequestParam String strength,
            @RequestParam BigDecimal price,
            @RequestParam int stockQuantity,
            @RequestParam MedicineCategory category,
            @RequestParam(required = false) boolean requiresPrescription,
            @RequestParam String expiryDate,
            RedirectAttributes redirectAttributes) {

        Medicine medicine = Medicine.builder()
                .name(name)
                .genericName(genericName)
                .doctorDescription(doctorDescription)
                .usageInstructions(usageInstructions)
                .sideEffects(sideEffects)
                .contraindications(contraindications)
                .manufacturer(manufacturer)
                .dosageForm(dosageForm)
                .strength(strength)
                .price(price)
                .stockQuantity(stockQuantity)
                .category(category)
                .requiresPrescription(requiresPrescription)
                .available(true)
                .expiryDate(LocalDate.parse(expiryDate))
                .build();

        if (id != null) {
            medicine.setId(id);
        }

        medicineService.saveMedicine(medicine);
        redirectAttributes.addFlashAttribute("successMessage", "Medicine saved successfully.");
        return "redirect:/admin/medicines";
    }

    @GetMapping("/medicines/edit/{id}")
    public String editMedicineForm(@PathVariable Long id, Model model) {
        Medicine medicine = medicineService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Medicine not found: " + id));
        model.addAttribute("medicine", medicine);
        model.addAttribute("categories", MedicineCategory.values());
        return "admin/medicine-form";
    }

    @PostMapping("/medicines/delete/{id}")
    public String deleteMedicine(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        medicineService.deleteMedicine(id);
        redirectAttributes.addFlashAttribute("successMessage", "Medicine deleted.");
        return "redirect:/admin/medicines";
    }

    @GetMapping("/orders")
    public String manageOrders(Model model) {
        model.addAttribute("orders", orderService.findAllOrders());
        model.addAttribute("statuses", OrderStatus.values());
        return "admin/orders";
    }

    @PostMapping("/orders/{id}/status")
    public String updateOrderStatus(
            @PathVariable Long id,
            @RequestParam OrderStatus status,
            RedirectAttributes redirectAttributes) {

        orderService.updateOrderStatus(id, status);
        redirectAttributes.addFlashAttribute("successMessage", "Order status updated.");
        return "redirect:/admin/orders";
    }

    @GetMapping("/users")
    public String manageUsers(Model model) {
        model.addAttribute("users", userService.findAllUsers());
        return "admin/users";
    }

    @GetMapping("/prescriptions")
    public String managePrescriptions(Model model) {
        model.addAttribute("prescriptions", prescriptionService.findAll());
        return "admin/prescriptions";
    }

    @PostMapping("/prescriptions/{id}/verify")
    public String verifyPrescription(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        prescriptionService.verifyPrescription(id);
        redirectAttributes.addFlashAttribute("successMessage", "Prescription verified.");
        return "redirect:/admin/prescriptions";
    }
}
