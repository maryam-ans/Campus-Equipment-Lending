package edu.sst.campusequipmentlending.dto;

import java.util.Set;

public record LendingDeskProfileResponse(
        Long id,
        String deskName,
        String contactEmail,
        String equipmentSummary,
        Set<String> supportedCategories
) {
}
