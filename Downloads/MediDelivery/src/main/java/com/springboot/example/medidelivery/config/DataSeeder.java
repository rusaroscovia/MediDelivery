package com.springboot.example.medidelivery.config;

import com.springboot.example.medidelivery.model.*;
import com.springboot.example.medidelivery.repository.MedicineRepository;
import com.springboot.example.medidelivery.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final MedicineRepository medicineRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedMedicines();
    }

    private void seedUsers() {
        if (userRepository.count() > 0) return;

        User admin = User.builder()
                .fullName("Admin GOODLIFE")
                .email("admin@goodlife.rw")
                .password(passwordEncoder.encode("admin123"))
                .phone("+250788000001")
                .address("KG 7 Ave, Kigali")
                .district("Kigali")
                .sector("Gasabo")
                .role(Role.ADMIN)
                .build();

        User agent = User.builder()
                .fullName("Jean Delivery")
                .email("agent@goodlife.rw")
                .password(passwordEncoder.encode("agent123"))
                .phone("+250788000002")
                .address("KN 3 Rd, Kigali")
                .district("Kigali")
                .sector("Nyarugenge")
                .role(Role.DELIVERY_AGENT)
                .build();

        User customer = User.builder()
                .fullName("Marie Uwase")
                .email("marie@example.rw")
                .password(passwordEncoder.encode("customer123"))
                .phone("+250788000003")
                .address("KG 15 Ave, Kigali")
                .district("Kigali")
                .sector("Kicukiro")
                .role(Role.CUSTOMER)
                .build();

        userRepository.saveAll(List.of(admin, agent, customer));
    }

    private void seedMedicines() {
        if (medicineRepository.count() > 0) return;

        List<Medicine> medicines = List.of(
            Medicine.builder()
                .name("Amoxicillin 500mg")
                .genericName("Amoxicillin")
                .doctorDescription("Amoxicillin is a broad-spectrum penicillin antibiotic used to treat bacterial infections including pneumonia, bronchitis, ear infections, urinary tract infections, and skin infections. Prescribed by physicians when bacterial infection is confirmed or strongly suspected.")
                .usageInstructions("Take one capsule three times daily with or without food. Complete the full course even if symptoms improve. Space doses evenly throughout the day.")
                .sideEffects("Nausea, diarrhea, stomach upset, skin rash. Rare: severe allergic reaction.")
                .contraindications("Penicillin allergy, mononucleosis. Use with caution in renal impairment.")
                .manufacturer("LABOPHAR Rwanda")
                .dosageForm("Capsule")
                .strength("500mg")
                .price(BigDecimal.valueOf(2500))
                .stockQuantity(200)
                .category(MedicineCategory.ANTIBIOTICS)
                .requiresPrescription(true)
                .available(true)
                .expiryDate(LocalDate.of(2027, 6, 30))
                .build(),

            Medicine.builder()
                .name("Paracetamol 500mg")
                .genericName("Paracetamol / Acetaminophen")
                .doctorDescription("Paracetamol is a widely used analgesic and antipyretic. Recommended by doctors for mild to moderate pain relief including headache, toothache, muscle aches, and fever reduction. Safe for most patients when used at recommended doses.")
                .usageInstructions("Take 1-2 tablets every 4-6 hours as needed. Do not exceed 8 tablets in 24 hours. Take with water.")
                .sideEffects("Generally well tolerated. Rare: liver damage with overdose.")
                .contraindications("Severe liver disease. Avoid alcohol during treatment.")
                .manufacturer("CIPLA Quality Chemical")
                .dosageForm("Tablet")
                .strength("500mg")
                .price(BigDecimal.valueOf(500))
                .stockQuantity(500)
                .category(MedicineCategory.ANALGESICS)
                .requiresPrescription(false)
                .available(true)
                .expiryDate(LocalDate.of(2027, 12, 31))
                .build(),

            Medicine.builder()
                .name("Metformin 850mg")
                .genericName("Metformin Hydrochloride")
                .doctorDescription("Metformin is the first-line medication for type 2 diabetes management. Doctors prescribe it to lower blood glucose levels by decreasing hepatic glucose production and improving insulin sensitivity. Often combined with lifestyle modifications.")
                .usageInstructions("Take with meals to reduce gastrointestinal side effects. Start with one tablet daily and increase as directed by your doctor. Monitor blood glucose regularly.")
                .sideEffects("Nausea, diarrhea, stomach pain, metallic taste. Rare: lactic acidosis.")
                .contraindications("Renal impairment (eGFR <30), liver disease, heart failure, contrast dye procedures.")
                .manufacturer("Strides Pharma")
                .dosageForm("Tablet")
                .strength("850mg")
                .price(BigDecimal.valueOf(1800))
                .stockQuantity(150)
                .category(MedicineCategory.ANTIDIABETICS)
                .requiresPrescription(true)
                .available(true)
                .expiryDate(LocalDate.of(2026, 9, 30))
                .build(),

            Medicine.builder()
                .name("Amlodipine 5mg")
                .genericName("Amlodipine Besylate")
                .doctorDescription("Amlodipine is a calcium channel blocker prescribed by cardiologists and general practitioners for hypertension and angina. It relaxes blood vessels and reduces the heart's workload, effectively lowering blood pressure and preventing chest pain episodes.")
                .usageInstructions("Take one tablet once daily at the same time each day. Can be taken with or without food. Do not stop taking without consulting your doctor.")
                .sideEffects("Ankle swelling, flushing, headache, dizziness, fatigue.")
                .contraindications("Severe hypotension, cardiogenic shock, unstable angina.")
                .manufacturer("Pfizer")
                .dosageForm("Tablet")
                .strength("5mg")
                .price(BigDecimal.valueOf(3200))
                .stockQuantity(120)
                .category(MedicineCategory.ANTIHYPERTENSIVES)
                .requiresPrescription(true)
                .available(true)
                .expiryDate(LocalDate.of(2027, 3, 31))
                .build(),

            Medicine.builder()
                .name("Vitamin C 1000mg")
                .genericName("Ascorbic Acid")
                .doctorDescription("Vitamin C is an essential nutrient and antioxidant. Doctors recommend supplementation for immune system support, wound healing, and prevention of scurvy. Particularly beneficial during illness, stress, or when dietary intake is insufficient.")
                .usageInstructions("Take one tablet daily with water, preferably with a meal. Can be taken long-term as a dietary supplement.")
                .sideEffects("High doses may cause stomach upset, diarrhea, kidney stones in susceptible individuals.")
                .contraindications("Kidney stones history. Caution with doses above 2000mg daily.")
                .manufacturer("BIOPHARMA Rwanda")
                .dosageForm("Effervescent Tablet")
                .strength("1000mg")
                .price(BigDecimal.valueOf(1200))
                .stockQuantity(300)
                .category(MedicineCategory.VITAMINS_SUPPLEMENTS)
                .requiresPrescription(false)
                .available(true)
                .expiryDate(LocalDate.of(2027, 8, 31))
                .build(),

            Medicine.builder()
                .name("Artemether-Lumefantrine 20/120mg")
                .genericName("Artemether + Lumefantrine")
                .doctorDescription("This combination antimalarial is the WHO-recommended first-line treatment for uncomplicated Plasmodium falciparum malaria. Prescribed after confirmed malaria diagnosis via rapid diagnostic test or microscopy. Highly effective against malaria parasites in Rwanda.")
                .usageInstructions("Take with food or a fatty drink to improve absorption. Standard adult course: 4 tablets twice daily for 3 days (total 6 doses). Complete the full course.")
                .sideEffects("Headache, dizziness, nausea, vomiting, abdominal pain, fatigue.")
                .contraindications("First trimester of pregnancy, severe malaria (use IV artesunate instead), QT prolongation.")
                .manufacturer("Novartis (Coartem)")
                .dosageForm("Tablet")
                .strength("20mg/120mg")
                .price(BigDecimal.valueOf(4500))
                .stockQuantity(180)
                .category(MedicineCategory.ANTIPARASITICS)
                .requiresPrescription(true)
                .available(true)
                .expiryDate(LocalDate.of(2026, 12, 31))
                .build(),

            Medicine.builder()
                .name("Omeprazole 20mg")
                .genericName("Omeprazole")
                .doctorDescription("Omeprazole is a proton pump inhibitor prescribed for gastroesophageal reflux disease (GERD), peptic ulcers, and Helicobacter pylori eradication. Doctors recommend it to reduce stomach acid production and allow healing of the esophagus and stomach lining.")
                .usageInstructions("Take 30 minutes before the first meal of the day. Swallow capsule whole. Duration of treatment as directed by your doctor.")
                .sideEffects("Headache, nausea, diarrhea, abdominal pain. Long-term use: magnesium deficiency, bone fracture risk.")
                .contraindications("Hypersensitivity to proton pump inhibitors. Caution with long-term use.")
                .manufacturer("AstraZeneca")
                .dosageForm("Capsule")
                .strength("20mg")
                .price(BigDecimal.valueOf(1500))
                .stockQuantity(250)
                .category(MedicineCategory.GASTROINTESTINAL)
                .requiresPrescription(false)
                .available(true)
                .expiryDate(LocalDate.of(2027, 5, 31))
                .build(),

            Medicine.builder()
                .name("Salbutamol Inhaler 100mcg")
                .genericName("Salbutamol / Albuterol")
                .doctorDescription("Salbutamol is a short-acting beta-2 agonist bronchodilator prescribed by pulmonologists and general practitioners for relief of bronchospasm in asthma and COPD. It rapidly opens airways during acute attacks and is used as a rescue inhaler.")
                .usageInstructions("Shake well before use. Inhale 1-2 puffs as needed for symptom relief. Maximum 4 puffs in 24 hours unless directed otherwise. Rinse mouth after use.")
                .sideEffects("Tremor, palpitations, headache, nervousness, hypokalemia with high doses.")
                .contraindications("Hypersensitivity to salbutamol. Use with caution in cardiovascular disease.")
                .manufacturer("GlaxoSmithKline")
                .dosageForm("Inhaler")
                .strength("100mcg/dose")
                .price(BigDecimal.valueOf(5500))
                .stockQuantity(80)
                .category(MedicineCategory.RESPIRATORY)
                .requiresPrescription(true)
                .available(true)
                .expiryDate(LocalDate.of(2026, 11, 30))
                .build()
        );

        medicineRepository.saveAll(medicines);
    }
}
