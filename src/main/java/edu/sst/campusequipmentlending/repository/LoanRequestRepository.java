package edu.sst.campusequipmentlending.repository;

import edu.sst.campusequipmentlending.entity.LoanRequest;
import edu.sst.campusequipmentlending.entity.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface LoanRequestRepository extends JpaRepository<LoanRequest, Long> {

    List<LoanRequest> findByStudent_IdOrderByCreatedAtDesc(Long studentId);

    List<LoanRequest> findByStatusOrderByCreatedAtAsc(LoanStatus status);

    List<LoanRequest> findByEquipmentItem_IdAndStatus(Long itemId, LoanStatus status);

    @Query("""
            select l from LoanRequest l
            where l.equipmentItem.id = :itemId
              and l.status in :statuses
              and l.startDate <= :endDate
              and l.endDate >= :startDate
            """)
    List<LoanRequest> findOverlapping(
            @Param("itemId") Long itemId,
            @Param("statuses") Collection<LoanStatus> statuses,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
