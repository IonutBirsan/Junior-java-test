package com.example.carins.service;

import com.example.carins.model.Car;
import com.example.carins.model.InsuranceClaim;
import com.example.carins.model.InsurancePolicy;
import com.example.carins.repo.CarRepository;
import com.example.carins.repo.InsuranceClaimRepository;
import com.example.carins.repo.InsurancePolicyRepository;
import com.example.carins.web.dto.CarHistoryEventDto;
import com.example.carins.web.dto.CarHistoryEventType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class CarService {

    private final CarRepository carRepository;
    private final InsurancePolicyRepository policyRepository;
    private final InsuranceClaimRepository claimRepository;


    public CarService(CarRepository carRepository, InsurancePolicyRepository policyRepository, InsuranceClaimRepository claimRepository) {
        this.carRepository = carRepository;
        this.policyRepository = policyRepository;
        this.claimRepository = claimRepository;
    }

    public List<Car> listCars() {
        return carRepository.findAll();
    }

    public boolean isInsuranceValid(Long carId, LocalDate date) {
        if (carId == null || date == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "carId and date must be provided");
        }

        if (!carRepository.existsById(carId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Car not found");
        }
        return policyRepository.existsActiveOnDate(carId, date);
    }

    public InsuranceClaim registerClaim(Long cardId, LocalDate claimDate, String description, BigDecimal amount) {

        Car car = carRepository.findById(cardId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "This car was not found"));

        InsuranceClaim insuranceClaim = new InsuranceClaim(car, claimDate, description, amount);
        return claimRepository.save(insuranceClaim);
    }

    public List<CarHistoryEventDto> getCarHistory(Long carId) {
        if (!carRepository.existsById(carId)) {                  // verific sa fie masina in db
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "This car was not found");
        }
        //de adus insurance si insurance claims
        List<InsurancePolicy> policies = policyRepository.findByCarId(carId);
        List<InsuranceClaim> claims = claimRepository.findByCarIdOrderByClaimDateAsc(carId);

        //de mapat la history event dto

        List<CarHistoryEventDto> carHistoryList = new ArrayList<>();

        for (InsurancePolicy policy : policies) {
            carHistoryList.add(
                    new CarHistoryEventDto(
                            CarHistoryEventType.POLICY,
                            policy.getStartDate(),
                            "Policy valid until " + policy.getEndDate())
            );
        }

        for (InsuranceClaim claim : claims) {
            carHistoryList.add(
                    new CarHistoryEventDto(
                            CarHistoryEventType.CLAIM,
                            claim.getClaimDate(),
                            claim.getDescription()
                    )
            );
        }

        carHistoryList.sort(Comparator.comparing(CarHistoryEventDto::getDate));

        return carHistoryList;
    }

}
