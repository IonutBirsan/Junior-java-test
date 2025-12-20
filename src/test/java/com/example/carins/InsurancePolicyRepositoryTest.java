package com.example.carins;

import com.example.carins.model.Car;
import com.example.carins.model.InsurancePolicy;
import com.example.carins.model.Owner;
import com.example.carins.repo.CarRepository;
import com.example.carins.repo.InsurancePolicyRepository;
import com.example.carins.repo.OwnerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.sql.init.mode=never",
        "spring.datasource.initialization-mode=never",
        "spring.jpa.defer-datasource-initialization=false"
})
public class InsurancePolicyRepositoryTest {

    @Autowired
    private InsurancePolicyRepository policyRepo;

    @Autowired
    private CarRepository carRepo;

    @Autowired
    private OwnerRepository ownerRepo;


    Owner owner = new Owner("Test Owner", "test@example.com");
    Car car = new Car(
            "TESTVIN12345",
            "Dacia",
            "Logan",
            2020,
            owner);


    @Test
    void savingPolicyWithoutEndDateShouldFailValidation() {

        InsurancePolicy policy = new InsurancePolicy(
                car,
                "Allianz",
                LocalDate.of(2024, 1, 1),
                null);

        assertThrows(Exception.class, () -> {
            policyRepo.saveAndFlush(policy);
        });
    }

    @Test
    void savingValidPolicyShouldSucceed() {

        ownerRepo.save(owner);
        carRepo.save(car);

        InsurancePolicy policy = new InsurancePolicy(
                car,
                "Allianz",
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 12, 31)
        );

        InsurancePolicy saved = policyRepo.saveAndFlush(policy);

        assertNotNull(saved.getId(), "Policy should receive an ID after save");
        assertEquals(car.getId(), saved.getCar().getId());
        assertEquals(LocalDate.of(2024, 12, 31), saved.getEndDate());
    }

}
