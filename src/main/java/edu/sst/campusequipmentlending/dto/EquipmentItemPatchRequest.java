package edu.sst.campusequipmentlending.dto;

import java.util.Set;

public record EquipmentItemPatchRequest(
        String assetTag,
        String assetName,
        String description,
        Set<String> categories,
        Long ownerId,
        Boolean active
) {
}
