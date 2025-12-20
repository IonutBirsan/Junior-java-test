package com.example.carins.web;

import com.example.carins.model.Car;
import com.example.carins.model.InsuranceClaim;
import com.example.carins.service.CarService;
import com.example.carins.web.dto.CarDto;
import com.example.carins.web.dto.CarHistoryEventDto;
import com.example.carins.web.dto.InsuranceClaimCreateRequest;
import com.example.carins.web.dto.InsuranceClaimResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class CarController {

    private final CarService service;

    public CarController(CarService service) {
        this.service = service;
    }

    @GetMapping("/cars")
    public List<CarDto> getCars() {

        return service.listCars().stream().map(this::toDto).toList();
    }

    @GetMapping("/cars/{carId}/insurance-valid")
    public ResponseEntity<?> isInsuranceValid(@PathVariable Long carId, @RequestParam String date) {

        LocalDate dateProcessed;

        try {
            dateProcessed = LocalDate.parse(date);
        } catch (DateTimeException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid date format, YYYY-MM-DD"
            );
        }
        int insuranceYear = dateProcessed.getYear();
        if (insuranceYear < 1950 || insuranceYear > 2026) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Date must be between 1950-2026"
            );
        }

        boolean valid = service.isInsuranceValid(carId, dateProcessed);
        return ResponseEntity.ok(new InsuranceValidityResponse(carId, dateProcessed.toString(), valid));
    }

    @PostMapping("/cars/{carId}/claims")
    public ResponseEntity<?> registerInsuranceClaim(@PathVariable Long carId,
                                                    @Valid @RequestBody InsuranceClaimCreateRequest request) {

        InsuranceClaim claim = service.registerClaim(carId, request.getClaimDate(), request.getDescription(), request.getAmount());

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(claim.getId())
                .toUri();

        InsuranceClaimResponse response = new InsuranceClaimResponse(
                claim.getId(),
                claim.getCar().getId(),
                claim.getClaimDate(),
                claim.getDescription(),
                claim.getAmount()
        );

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/cars/{carId}/history")
    public ResponseEntity<?> getCarHistory(@PathVariable Long carId) {

        List<CarHistoryEventDto> carHistoryEventDtos = service.getCarHistory(carId);

        return ResponseEntity.ok(carHistoryEventDtos);
    }


    private CarDto toDto(Car c) {
        var o = c.getOwner();
        return new CarDto(c.getId(), c.getVin(), c.getMake(), c.getModel(), c.getYearOfManufacture(),
                o != null ? o.getId() : null,
                o != null ? o.getName() : null,
                o != null ? o.getEmail() : null);
    }

    public record InsuranceValidityResponse(Long carId, String date, boolean valid) {
    }
}
