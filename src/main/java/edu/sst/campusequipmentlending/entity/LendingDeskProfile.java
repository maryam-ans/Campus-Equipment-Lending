package edu.sst.campusequipmentlending.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "lending_desk_profiles")
public class LendingDeskProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String deskName;

    @Column(nullable = false, unique = true)
    private String contactEmail;

    @Column(nullable = false)
    private String equipmentSummary;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "lending_desk_supported_categories",
            joinColumns = @JoinColumn(name = "profile_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private Set<EquipmentCategory> supportedCategories = new HashSet<>();

    protected LendingDeskProfile() {
    }

    public LendingDeskProfile(String deskName, String contactEmail, String equipmentSummary) {
        this.deskName = deskName;
        this.contactEmail = contactEmail;
        this.equipmentSummary = equipmentSummary;
    }

    public Long getId() {
        return id;
    }

    public String getDeskName() {
        return deskName;
    }

    public void setDeskName(String deskName) {
        this.deskName = deskName;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getEquipmentSummary() {
        return equipmentSummary;
    }

    public void setEquipmentSummary(String equipmentSummary) {
        this.equipmentSummary = equipmentSummary;
    }

    public Set<EquipmentCategory> getSupportedCategories() {
        return supportedCategories;
    }

    public void setSupportedCategories(Set<EquipmentCategory> supportedCategories) {
        this.supportedCategories = supportedCategories;
    }
}
