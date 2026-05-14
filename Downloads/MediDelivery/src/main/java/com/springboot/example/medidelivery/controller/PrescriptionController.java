package com.springboot.example.medidelivery.controller;

import com.springboot.example.medidelivery.model.Prescription;
import com.springboot.example.medidelivery.model.User;
import com.springboot.example.medidelivery.service.PrescriptionService;
import com.springboot.example.medidelivery.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/prescriptions")
@RequiredArgsConstructor
public class PrescriptionController {

    private final PrescriptionService prescriptionService;
    private final UserService userService;

    @GetMapping
    public String myPrescriptions(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User currentUser = userService.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("User not found"));

        model.addAttribute("prescriptions", prescriptionService.findByCustomer(currentUser));
        return "prescriptions/list";
    }

    @GetMapping("/new")
    public String newPrescriptionForm(Model model) {
        model.addAttribute("prescription", new Prescription());
        return "prescriptions/new";
    }

    @PostMapping("/submit")
    public String submitPrescription(
            @RequestParam String doctorName,
            @RequestParam String hospitalClinic,
            @RequestParam String prescriptionDetails,
            @RequestParam String prescriptionDate,
            @RequestParam String expiryDate,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        User currentUser = userService.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("User not found"));

        Prescription prescription = Prescription.builder()
                .customer(currentUser)
                .doctorName(doctorName)
                .hospitalClinic(hospitalClinic)
                .prescriptionDetails(prescriptionDetails)
                .prescriptionDate(LocalDate.parse(prescriptionDate))
                .expiryDate(LocalDate.parse(expiryDate))
                .build();

        prescriptionService.savePrescription(prescription);
        redirectAttributes.addFlashAttribute("successMessage", "Prescription submitted successfully. Our pharmacist will verify it shortly.");
        return "redirect:/prescriptions";
    }
}
