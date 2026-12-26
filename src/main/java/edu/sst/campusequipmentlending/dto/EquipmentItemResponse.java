package edu.sst.campusequipmentlending.dto;

import edu.sst.campusequipmentlending.entity.EquipmentItem;

import java.time.LocalDateTime;
import java.util.List;

public class EquipmentItemResponse {

    private Long id;
    private String assetName;
    private String description;
    private List<String> equipmentCategories;
    private Long ownerId;
    private String ownerDeskName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public EquipmentItemResponse() {}

    public static EquipmentItemResponse from(EquipmentItem entity) {
        EquipmentItemResponse dto = new EquipmentItemResponse();
        dto.setId(entity.getId());
        dto.setAssetName(entity.getAssetName());
        dto.setDescription(entity.getDescription());
        dto.setEquipmentCategories(
                entity.getEquipmentCategories() != null ? List.copyOf(entity.getEquipmentCategories()) : List.of()
        );
        if (entity.getOwner() != null) {
            dto.setOwnerId(entity.getOwner().getId());
            dto.setOwnerDeskName(entity.getOwner().getDeskName());
        }
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAssetName() { return assetName; }
    public void setAssetName(String assetName) { this.assetName = assetName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<String> getEquipmentCategories() { return equipmentCategories; }
    public void setEquipmentCategories(List<String> equipmentCategories) { this.equipmentCategories = equipmentCategories; }

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }

    public String getOwnerDeskName() { return ownerDeskName; }
    public void setOwnerDeskName(String ownerDeskName) { this.ownerDeskName = ownerDeskName; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
