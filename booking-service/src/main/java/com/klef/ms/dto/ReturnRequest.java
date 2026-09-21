package com.klef.ms.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReturnRequest {

    @NotNull(message = "Odometer reading is required")
    private Double odometerReading;

    private String conditionNotes;

    @NotNull(message = "Damage flag is required")
    private Boolean damageFlag;
}