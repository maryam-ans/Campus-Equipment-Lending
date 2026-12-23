package edu.sst.campusequipmentlending.dto;

import java.util.Set;

public record EquipmentItemResponse(
        Long id,
        String assetTag,
        String assetName,
        String description,
        Set<String> categories,
        Long ownerId,
        String ownerDeskName
) {
}
