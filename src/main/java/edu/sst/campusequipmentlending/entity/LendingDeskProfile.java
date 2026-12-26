package edu.sst.campusequipmentlending.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "lending_desk_profiles")
public class LendingDeskProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "desk_name", nullable = false, length = 100)
    private String deskName;

    @Column(name = "email", nullable = false, unique = true, length = 254)
    private String email;

    @Column(name = "equipment_summary", nullable = false, length = 1000)
    private String equipmentSummary;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "lending_desk_profile_categories",
            joinColumns = @JoinColumn(name = "profile_id")
    )
    @Column(name = "category_tag", nullable = false, length = 40)
    private List<String> supportedCategories = new ArrayList<>();

    @OneToMany(mappedBy = "owner", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<EquipmentItem> equipmentItems = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDeskName() { return deskName; }
    public void setDeskName(String deskName) { this.deskName = deskName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getEquipmentSummary() { return equipmentSummary; }
    public void setEquipmentSummary(String equipmentSummary) { this.equipmentSummary = equipmentSummary; }

    public List<String> getSupportedCategories() { return supportedCategories; }
    public void setSupportedCategories(List<String> supportedCategories) {
        this.supportedCategories = supportedCategories != null ? new ArrayList<>(supportedCategories) : new ArrayList<>();
    }

    public List<EquipmentItem> getEquipmentItems() { return equipmentItems; }
    public void setEquipmentItems(List<EquipmentItem> equipmentItems) { this.equipmentItems = equipmentItems; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
