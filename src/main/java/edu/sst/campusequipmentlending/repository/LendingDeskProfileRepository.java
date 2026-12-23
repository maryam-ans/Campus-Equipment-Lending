package edu.sst.campusequipmentlending.repository;

import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LendingDeskProfileRepository extends JpaRepository<LendingDeskProfile, Long> {

    @Query("select p from LendingDeskProfile p where lower(p.contactEmail) = lower(:email)")
    Optional<LendingDeskProfile> findByEmailIgnoreCase(@Param("email") String contactEmail);

    @Query("""
            select distinct p
            from LendingDeskProfile p
            left join p.supportedCategories c
            where lower(p.deskName) = lower(:tag)
               or lower(p.contactEmail) = lower(:tag)
               or lower(c.name) = lower(:tag)
            """)
    List<LendingDeskProfile> findDistinctByTag(@Param("tag") String tag);
}
