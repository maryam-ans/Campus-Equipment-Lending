package edu.sst.campusequipmentlending.dto;

import edu.sst.campusequipmentlending.entity.LoanStatus;

import java.time.Instant;
import java.time.LocalDate;

public record LoanResponse(
        Long id,
        Long studentId,
        String studentName,
        Long equipmentItemId,
        String equipmentName,
        LocalDate startDate,
        LocalDate endDate,
        LoanStatus status,
        Instant pickupTimestamp,
        Instant returnTimestamp,
        Instant createdAt
) {
}
