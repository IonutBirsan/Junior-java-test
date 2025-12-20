package com.example.carins.web.dto;

import java.time.LocalDate;

public class CarHistoryEventDto {

    private final CarHistoryEventType type;
    private final LocalDate date;
    private final String description;

    public CarHistoryEventDto(CarHistoryEventType type, LocalDate date, String description) {
        this.type = type;
        this.date = date;
        this.description = description;
    }

    public CarHistoryEventType getType() {
        return type;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }
}
