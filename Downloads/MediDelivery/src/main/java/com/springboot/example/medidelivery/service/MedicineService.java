package com.springboot.example.medidelivery.service;

import com.springboot.example.medidelivery.model.Medicine;
import com.springboot.example.medidelivery.model.MedicineCategory;
import com.springboot.example.medidelivery.repository.MedicineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class MedicineService {

    private final MedicineRepository medicineRepository;

    public List<Medicine> findAllAvailable() {
        return medicineRepository.findByAvailableTrue();
    }

    public List<Medicine> findAll() {
        return medicineRepository.findAll();
    }

    public Optional<Medicine> findById(Long id) {
        return medicineRepository.findById(id);
    }

    public List<Medicine> searchMedicines(String keyword) {
        return medicineRepository.searchByKeyword(keyword);
    }

    public List<Medicine> findByCategory(MedicineCategory category) {
        return medicineRepository.findByCategoryAndAvailableTrue(category);
    }

    public List<Medicine> findOtcMedicines() {
        return medicineRepository.findByRequiresPrescriptionFalseAndAvailableTrue();
    }

    public List<Medicine> findPrescriptionMedicines() {
        return medicineRepository.findByRequiresPrescriptionTrueAndAvailableTrue();
    }

    public Medicine saveMedicine(Medicine medicine) {
        return medicineRepository.save(medicine);
    }

    public void deleteMedicine(Long id) {
        medicineRepository.deleteById(id);
    }

    public Medicine updateStock(Long medicineId, int quantity) {
        Medicine medicine = medicineRepository.findById(medicineId)
                .orElseThrow(() -> new IllegalArgumentException("Medicine not found: " + medicineId));
        medicine.setStockQuantity(medicine.getStockQuantity() + quantity);
        return medicineRepository.save(medicine);
    }
}
