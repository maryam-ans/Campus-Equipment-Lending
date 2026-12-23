package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record LendingDeskProfileReplaceRequest(
        @NotBlank String deskName,
        @NotBlank @Email String contactEmail,
        @NotBlank String equipmentSummary,
        @NotNull Set<String> supportedCategories
) {
}
