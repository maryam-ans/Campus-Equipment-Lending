package edu.sst.campusequipmentlending.config;

import edu.sst.campusequipmentlending.entity.EquipmentCategory;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.EquipmentCategoryRepository;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import edu.sst.campusequipmentlending.entity.User;
import edu.sst.campusequipmentlending.entity.UserRole;
import edu.sst.campusequipmentlending.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Component
public class SampleDataInitializer implements ApplicationRunner {

    private final LendingDeskProfileRepository profileRepository;
    private final EquipmentItemRepository itemRepository;
    private final EquipmentCategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String staffEmail;
    private final String staffPassword;

    public SampleDataInitializer(
            LendingDeskProfileRepository profileRepository,
            EquipmentItemRepository itemRepository,
            EquipmentCategoryRepository categoryRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${staff.email}") String staffEmail,
            @Value("${staff.password}") String staffPassword) {
        this.profileRepository = profileRepository;
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.staffEmail = staffEmail;
        this.staffPassword = staffPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.findByEmailIgnoreCase(staffEmail).isEmpty()) {
            userRepository.save(new User(
                    "Campus Lending Staff",
                    staffEmail.trim().toLowerCase(),
                    passwordEncoder.encode(staffPassword),
                    UserRole.STAFF
            ));
        }
        LendingDeskProfile profile = profileRepository
                .findByEmailIgnoreCase("media-desk@example.test")
                .orElseGet(() -> {
                    LendingDeskProfile newProfile = new LendingDeskProfile(
                            "Media Lab Lending Desk",
                            "media-desk@example.test",
                            "Camera and audio equipment"
                    );
                    EquipmentCategory mediaCategory = getOrCreateCategory("media");
                    newProfile.setSupportedCategories(Set.of(mediaCategory));
                    return profileRepository.save(newProfile);
                });

        if (itemRepository.findByAssetTagIgnoreCase("CAM-014").isEmpty()) {
            EquipmentCategory cameraCategory = getOrCreateCategory("camera");
            EquipmentItem item = new EquipmentItem(
                    "CAM-014",
                    "Camera",
                    "Mirrorless camera kit with battery and bag",
                    profile
            );
            item.setCategories(Set.of(cameraCategory));
            itemRepository.save(item);
        }
    }

    private EquipmentCategory getOrCreateCategory(String name) {
        return categoryRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> categoryRepository.save(new EquipmentCategory(name)));
    }
}
