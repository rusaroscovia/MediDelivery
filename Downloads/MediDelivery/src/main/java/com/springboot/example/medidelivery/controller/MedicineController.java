package com.springboot.example.medidelivery.controller;

import com.springboot.example.medidelivery.model.Medicine;
import com.springboot.example.medidelivery.model.MedicineCategory;
import com.springboot.example.medidelivery.service.MedicineService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/medicines")
@RequiredArgsConstructor
public class MedicineController {

    private final MedicineService medicineService;

    @GetMapping
    public String listMedicines(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            Model model) {

        List<Medicine> medicines;

        if (search != null && !search.isBlank()) {
            medicines = medicineService.searchMedicines(search);
            model.addAttribute("searchQuery", search);
        } else if (category != null && !category.isBlank()) {
            medicines = medicineService.findByCategory(MedicineCategory.valueOf(category));
            model.addAttribute("selectedCategory", category);
        } else {
            medicines = medicineService.findAllAvailable();
        }

        model.addAttribute("medicines", medicines);
        model.addAttribute("categories", MedicineCategory.values());
        return "medicines/list";
    }

    @GetMapping("/{id}")
    public String medicineDetail(@PathVariable Long id, Model model) {
        Medicine medicine = medicineService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Medicine not found: " + id));
        model.addAttribute("medicine", medicine);
        return "medicines/detail";
    }
}
