package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.Email;

import java.util.Set;

public record LendingDeskProfilePatchRequest(
        String deskName,
        @Email String contactEmail,
        String equipmentSummary,
        Set<String> supportedCategories
) {
}
