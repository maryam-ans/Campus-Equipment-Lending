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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "equipment_items")
public class EquipmentItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String assetTag;

    @Column(nullable = false)
    private String assetName;

    @Column(nullable = false)
    private String description;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "equipment_item_categories",
            joinColumns = @JoinColumn(name = "item_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private Set<EquipmentCategory> categories = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private LendingDeskProfile owner;

    @Column(nullable = false)
    private boolean active = true;

    protected EquipmentItem() {
    }

    public EquipmentItem(String assetTag, String assetName, String description, LendingDeskProfile owner) {
        this.assetTag = assetTag;
        this.assetName = assetName;
        this.description = description;
        this.owner = owner;
    }

    public Long getId() {
        return id;
    }

    public String getAssetTag() {
        return assetTag;
    }

    public void setAssetTag(String assetTag) {
        this.assetTag = assetTag;
    }

    public String getAssetName() {
        return assetName;
    }

    public void setAssetName(String assetName) {
        this.assetName = assetName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Set<EquipmentCategory> getCategories() {
        return categories;
    }

    public void setCategories(Set<EquipmentCategory> categories) {
        this.categories = categories;
    }

    public LendingDeskProfile getOwner() {
        return owner;
    }

    public void setOwner(LendingDeskProfile owner) {
        this.owner = owner;
    }

    public boolean isActive() {
        return active;
    }

    public void retire() {
        this.active = false;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
