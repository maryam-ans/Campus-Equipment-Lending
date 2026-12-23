package edu.sst.campusequipmentlending.repository;

import edu.sst.campusequipmentlending.entity.EquipmentItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface EquipmentItemRepository extends JpaRepository<EquipmentItem, Long> {

    Optional<EquipmentItem> findByAssetTagIgnoreCase(String assetTag);

    @Query("""
            select distinct i
            from EquipmentItem i
            left join i.categories c
            where lower(i.assetTag) = lower(:tag)
               or lower(i.assetName) = lower(:tag)
               or lower(c.name) = lower(:tag)
            """)
    List<EquipmentItem> findDistinctByTag(@Param("tag") String tag);

    List<EquipmentItem> findByOwner_Id(Long ownerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from EquipmentItem i where i.id = :id")
    Optional<EquipmentItem> findByIdForUpdate(@Param("id") Long id);

    List<EquipmentItem> findByActiveTrue();

    @Query("""
            select distinct i from EquipmentItem i
            left join i.categories c
            where i.active = true
              and lower(c.name) = lower(:category)
            """)
    List<EquipmentItem> findAvailableByCategory(@Param("category") String category);
}
