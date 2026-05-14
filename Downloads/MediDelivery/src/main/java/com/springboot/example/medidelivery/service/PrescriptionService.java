package com.springboot.example.medidelivery.service;

import com.springboot.example.medidelivery.model.Prescription;
import com.springboot.example.medidelivery.model.User;
import com.springboot.example.medidelivery.repository.PrescriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;

    public Prescription savePrescription(Prescription prescription) {
        return prescriptionRepository.save(prescription);
    }

    public List<Prescription> findByCustomer(User customer) {
        return prescriptionRepository.findByCustomerOrderByUploadedAtDesc(customer);
    }

    public List<Prescription> findUnverified() {
        return prescriptionRepository.findByVerifiedFalse();
    }

    public Optional<Prescription> findById(Long id) {
        return prescriptionRepository.findById(id);
    }

    public Prescription verifyPrescription(Long id) {
        Prescription prescription = prescriptionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Prescription not found: " + id));
        prescription.setVerified(true);
        return prescriptionRepository.save(prescription);
    }

    public List<Prescription> findAll() {
        return prescriptionRepository.findAll();
    }
}
