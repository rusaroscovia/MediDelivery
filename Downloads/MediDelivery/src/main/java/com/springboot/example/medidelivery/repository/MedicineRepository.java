package com.springboot.example.medidelivery.repository;

import com.springboot.example.medidelivery.model.Medicine;
import com.springboot.example.medidelivery.model.MedicineCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, Long> {

    List<Medicine> findByAvailableTrue();

    List<Medicine> findByCategoryAndAvailableTrue(MedicineCategory category);

    @Query("SELECT m FROM Medicine m WHERE LOWER(m.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(m.genericName) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Medicine> searchByKeyword(@Param("keyword") String keyword);

    List<Medicine> findByRequiresPrescriptionFalseAndAvailableTrue();

    List<Medicine> findByRequiresPrescriptionTrueAndAvailableTrue();
}
