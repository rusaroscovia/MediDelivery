package com.springboot.example.medidelivery.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "medicines")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Medicine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    @NotBlank
    private String genericName;

    @Column(length = 2000)
    private String doctorDescription;

    @Column(length = 1000)
    private String usageInstructions;

    @Column(length = 500)
    private String sideEffects;

    @Column(length = 500)
    private String contraindications;

    private String manufacturer;

    private String dosageForm;

    private String strength;

    @Positive
    private BigDecimal price;

    private int stockQuantity;

    @Enumerated(EnumType.STRING)
    private MedicineCategory category;

    private boolean requiresPrescription;

    private boolean available;

    private String imageUrl;

    private LocalDate expiryDate;
}
