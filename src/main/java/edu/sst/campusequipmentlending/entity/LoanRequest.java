package edu.sst.campusequipmentlending.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "loan_requests")
public class LoanRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipment_item_id", nullable = false)
    private EquipmentItem equipmentItem;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LoanStatus status = LoanStatus.PENDING;

    private Instant pickupTimestamp;
    private Instant returnTimestamp;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void setCreatedAt() {
        createdAt = Instant.now();
    }

    protected LoanRequest() {
    }

    public LoanRequest(User student, EquipmentItem equipmentItem, LocalDate startDate, LocalDate endDate) {
        this.student = student;
        this.equipmentItem = equipmentItem;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public Long getId() { return id; }
    public User getStudent() { return student; }
    public EquipmentItem getEquipmentItem() { return equipmentItem; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public LoanStatus getStatus() { return status; }
    public void setStatus(LoanStatus status) { this.status = status; }
    public Instant getPickupTimestamp() { return pickupTimestamp; }
    public void setPickupTimestamp(Instant pickupTimestamp) { this.pickupTimestamp = pickupTimestamp; }
    public Instant getReturnTimestamp() { return returnTimestamp; }
    public void setReturnTimestamp(Instant returnTimestamp) { this.returnTimestamp = returnTimestamp; }
    public Instant getCreatedAt() { return createdAt; }
}
