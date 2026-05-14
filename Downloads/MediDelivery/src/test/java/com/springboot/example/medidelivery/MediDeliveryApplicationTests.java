package com.springboot.example.medidelivery;

import com.springboot.example.medidelivery.model.*;
import com.springboot.example.medidelivery.repository.MedicineRepository;
import com.springboot.example.medidelivery.repository.UserRepository;
import com.springboot.example.medidelivery.service.MedicineService;
import com.springboot.example.medidelivery.service.UserService;
import com.springboot.example.medidelivery.dto.UserRegistrationDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class MediDeliveryApplicationTests {

    @Autowired
    private UserService userService;

    @Autowired
    private MedicineService medicineService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    @Test
    void contextLoads() {
        assertNotNull(userService);
        assertNotNull(medicineService);
    }

    @Test
    void registerCustomer_shouldCreateUserWithCustomerRole() {
        UserRegistrationDto dto = UserRegistrationDto.builder()
                .fullName("Test User")
                .email("testuser@goodlife.rw")
                .password("password123")
                .phone("+250788999888")
                .address("KG 1 Ave")
                .district("Kigali")
                .sector("Gasabo")
                .build();

        User savedUser = userService.registerCustomer(dto);

        assertNotNull(savedUser.getId());
        assertEquals("Test User", savedUser.getFullName());
        assertEquals(Role.CUSTOMER, savedUser.getRole());
        assertTrue(savedUser.isActive());
    }

    @Test
    void registerCustomer_shouldFailOnDuplicateEmail() {
        UserRegistrationDto dto = UserRegistrationDto.builder()
                .fullName("Duplicate User")
                .email("duplicate@goodlife.rw")
                .password("password123")
                .phone("+250788111222")
                .address("KG 2 Ave")
                .district("Kigali")
                .sector("Kicukiro")
                .build();

        userService.registerCustomer(dto);

        assertThrows(IllegalArgumentException.class, () -> userService.registerCustomer(dto));
    }

    @Test
    void findUserByEmail_shouldReturnUser() {
        UserRegistrationDto dto = UserRegistrationDto.builder()
                .fullName("Email Test")
                .email("emailtest@goodlife.rw")
                .password("password123")
                .phone("+250788333444")
                .address("KN 1 Rd")
                .district("Kigali")
                .sector("Nyarugenge")
                .build();

        userService.registerCustomer(dto);

        Optional<User> found = userService.findByEmail("emailtest@goodlife.rw");
        assertTrue(found.isPresent());
        assertEquals("Email Test", found.get().getFullName());
    }

    @Test
    void saveMedicine_shouldPersistMedicine() {
        Medicine medicine = Medicine.builder()
                .name("Test Medicine 100mg")
                .genericName("Testamine")
                .doctorDescription("A test medicine for unit testing purposes.")
                .usageInstructions("Take one tablet daily.")
                .manufacturer("Test Pharma")
                .dosageForm("Tablet")
                .strength("100mg")
                .price(BigDecimal.valueOf(1000))
                .stockQuantity(50)
                .category(MedicineCategory.OTHER)
                .requiresPrescription(false)
                .available(true)
                .expiryDate(LocalDate.of(2028, 1, 1))
                .build();

        Medicine saved = medicineService.saveMedicine(medicine);

        assertNotNull(saved.getId());
        assertEquals("Test Medicine 100mg", saved.getName());
        assertEquals(MedicineCategory.OTHER, saved.getCategory());
    }

    @Test
    void searchMedicines_shouldReturnMatchingResults() {
        Medicine medicine = Medicine.builder()
                .name("Searchable Antibiotic")
                .genericName("Searchamine")
                .doctorDescription("Used for testing search functionality.")
                .usageInstructions("Take as directed.")
                .manufacturer("Search Pharma")
                .dosageForm("Capsule")
                .strength("250mg")
                .price(BigDecimal.valueOf(2000))
                .stockQuantity(100)
                .category(MedicineCategory.ANTIBIOTICS)
                .requiresPrescription(true)
                .available(true)
                .expiryDate(LocalDate.of(2027, 6, 30))
                .build();

        medicineService.saveMedicine(medicine);

        List<Medicine> results = medicineService.searchMedicines("Searchable");
        assertFalse(results.isEmpty());
        assertTrue(results.stream().anyMatch(m -> m.getName().contains("Searchable")));
    }

    @Test
    void findAvailableMedicines_shouldOnlyReturnAvailable() {
        Medicine unavailable = Medicine.builder()
                .name("Unavailable Medicine")
                .genericName("Unavailamine")
                .doctorDescription("This medicine is not available.")
                .usageInstructions("N/A")
                .manufacturer("Test Pharma")
                .dosageForm("Tablet")
                .strength("50mg")
                .price(BigDecimal.valueOf(500))
                .stockQuantity(0)
                .category(MedicineCategory.OTHER)
                .requiresPrescription(false)
                .available(false)
                .expiryDate(LocalDate.of(2027, 1, 1))
                .build();

        medicineService.saveMedicine(unavailable);

        List<Medicine> available = medicineService.findAllAvailable();
        assertTrue(available.stream().noneMatch(m -> m.getName().equals("Unavailable Medicine")));
    }
}
