package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record LoanRequestCreate(
        @NotNull Long equipmentItemId,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate
) {
}
