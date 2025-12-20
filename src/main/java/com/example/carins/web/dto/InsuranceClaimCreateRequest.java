package com.example.carins.web.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public class InsuranceClaimCreateRequest {

    @NotNull(message = "Provide claim date")
    private LocalDate claimDate;

    @NotBlank(message = "Please write a description")
    @Size(min = 0, max = 1000)
    private String description;

    @NotNull(message = "Please provide the amount claimed")
    @DecimalMin(value = "0.01", message = "Amount must be bigger that 0")
    private BigDecimal amount;

    public InsuranceClaimCreateRequest(LocalDate claimDate, String description, BigDecimal amount) {
        this.claimDate = claimDate;
        this.description = description;
        this.amount = amount;
    }

    public LocalDate getClaimDate() {
        return claimDate;
    }

    public void setClaimDate(LocalDate claimDate) {
        this.claimDate = claimDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
