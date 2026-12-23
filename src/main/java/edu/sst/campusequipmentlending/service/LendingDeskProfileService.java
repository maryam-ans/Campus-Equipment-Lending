package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.LendingDeskProfileCreateRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfilePatchRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileReplaceRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileResponse;
import edu.sst.campusequipmentlending.entity.EquipmentCategory;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.exception.DuplicateResourceException;
import edu.sst.campusequipmentlending.exception.ResourceNotFoundException;
import edu.sst.campusequipmentlending.repository.EquipmentCategoryRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class LendingDeskProfileService {

    private final LendingDeskProfileRepository profileRepository;
    private final EquipmentCategoryRepository categoryRepository;

    public LendingDeskProfileService(
            LendingDeskProfileRepository profileRepository,
            EquipmentCategoryRepository categoryRepository) {
        this.profileRepository = profileRepository;
        this.categoryRepository = categoryRepository;
    }

    public LendingDeskProfileResponse create(LendingDeskProfileCreateRequest request) {
        requireEmailAvailable(request.contactEmail(), null);

        LendingDeskProfile profile = new LendingDeskProfile(
                request.deskName().trim(),
                request.contactEmail().trim(),
                request.equipmentSummary().trim()
        );
        profile.setSupportedCategories(resolveCategories(request.supportedCategories()));
        return toResponse(profileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<LendingDeskProfileResponse> findAll() {
        return profileRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LendingDeskProfileResponse findById(Long id) {
        return toResponse(findProfile(id));
    }

    public LendingDeskProfileResponse replace(Long id, LendingDeskProfileReplaceRequest request) {
        LendingDeskProfile profile = findProfile(id);
        requireEmailAvailable(request.contactEmail(), id);

        profile.setDeskName(request.deskName().trim());
        profile.setContactEmail(request.contactEmail().trim());
        profile.setEquipmentSummary(request.equipmentSummary().trim());
        profile.setSupportedCategories(resolveCategories(request.supportedCategories()));
        return toResponse(profileRepository.save(profile));
    }

    public LendingDeskProfileResponse patch(Long id, LendingDeskProfilePatchRequest request) {
        LendingDeskProfile profile = findProfile(id);

        // PATCH intentionally ignores null values; explicit null never clears a field.
        if (request.deskName() != null) {
            profile.setDeskName(request.deskName().trim());
        }
        if (request.contactEmail() != null) {
            requireEmailAvailable(request.contactEmail(), id);
            profile.setContactEmail(request.contactEmail().trim());
        }
        if (request.equipmentSummary() != null) {
            profile.setEquipmentSummary(request.equipmentSummary().trim());
        }
        if (request.supportedCategories() != null) {
            profile.setSupportedCategories(resolveCategories(request.supportedCategories()));
        }
        return toResponse(profileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<LendingDeskProfileResponse> searchByTag(String tag) {
        return profileRepository.findDistinctByTag(tag.trim()).stream()
                .map(this::toResponse)
                .toList();
    }

    private LendingDeskProfile findProfile(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lending desk profile not found: " + id));
    }

    private void requireEmailAvailable(String email, Long currentId) {
        profileRepository.findByEmailIgnoreCase(email.trim()).ifPresent(profile -> {
            if (currentId == null || !profile.getId().equals(currentId)) {
                throw new DuplicateResourceException("Contact email already exists: " + email);
            }
        });
    }

    private Set<EquipmentCategory> resolveCategories(Set<String> names) {
        if (names == null) {
            return new HashSet<>();
        }
        Set<EquipmentCategory> categories = new HashSet<>();
        for (String name : names) {
            if (name == null || name.trim().isEmpty()) {
                continue;
            }
            String trimmedName = name.trim();
            EquipmentCategory category = categoryRepository.findByNameIgnoreCase(trimmedName)
                    .orElseGet(() -> categoryRepository.save(new EquipmentCategory(trimmedName)));
            categories.add(category);
        }
        return categories;
    }

    private LendingDeskProfileResponse toResponse(LendingDeskProfile profile) {
        Set<String> categories = profile.getSupportedCategories().stream()
                .map(EquipmentCategory::getName)
                .collect(Collectors.toCollection(java.util.TreeSet::new));
        return new LendingDeskProfileResponse(
                profile.getId(),
                profile.getDeskName(),
                profile.getContactEmail(),
                profile.getEquipmentSummary(),
                categories
        );
    }
}
