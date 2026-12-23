package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record EquipmentItemReplaceRequest(
        @NotBlank String assetTag,
        @NotBlank String assetName,
        @NotBlank String description,
        @NotNull Set<String> categories,
        @NotNull Long ownerId
) {
}
