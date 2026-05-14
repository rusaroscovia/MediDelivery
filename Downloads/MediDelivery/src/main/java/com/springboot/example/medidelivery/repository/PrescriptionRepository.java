package com.springboot.example.medidelivery.repository;

import com.springboot.example.medidelivery.model.Prescription;
import com.springboot.example.medidelivery.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    List<Prescription> findByCustomerOrderByUploadedAtDesc(User customer);

    List<Prescription> findByVerifiedFalse();
}
