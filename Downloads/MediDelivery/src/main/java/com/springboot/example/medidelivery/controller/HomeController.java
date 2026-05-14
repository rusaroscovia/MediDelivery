package com.springboot.example.medidelivery.controller;

import com.springboot.example.medidelivery.service.MedicineService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final MedicineService medicineService;

    @GetMapping({"/", "/home"})
    public String home(Model model) {
        model.addAttribute("featuredMedicines", medicineService.findOtcMedicines());
        return "home";
    }
}
