package edu.sst.campusequipmentlending.dto;

import edu.sst.campusequipmentlending.entity.LendingDeskProfile;

import java.time.LocalDateTime;
import java.util.List;

public class LendingDeskProfileResponse {

    private Long id;
    private String deskName;
    private String email;
    private String equipmentSummary;
    private List<String> supportedCategories;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public LendingDeskProfileResponse() {}

    public static LendingDeskProfileResponse from(LendingDeskProfile entity) {
        LendingDeskProfileResponse dto = new LendingDeskProfileResponse();
        dto.setId(entity.getId());
        dto.setDeskName(entity.getDeskName());
        dto.setEmail(entity.getEmail());
        dto.setEquipmentSummary(entity.getEquipmentSummary());
        dto.setSupportedCategories(
                entity.getSupportedCategories() != null ? List.copyOf(entity.getSupportedCategories()) : List.of()
        );
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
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
    public void setSupportedCategories(List<String> supportedCategories) { this.supportedCategories = supportedCategories; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
