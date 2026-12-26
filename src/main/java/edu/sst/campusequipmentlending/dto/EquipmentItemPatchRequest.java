package edu.sst.campusequipmentlending.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

public class EquipmentItemPatchRequest {

    private String assetName;
    private String description;
    private List<String> equipmentCategories;
    private Long ownerId;

    @JsonIgnore
    private boolean assetNameProvided;
    @JsonIgnore
    private boolean descriptionProvided;
    @JsonIgnore
    private boolean equipmentCategoriesProvided;
    @JsonIgnore
    private boolean ownerIdProvided;

    public String getAssetName() { return assetName; }
    public void setAssetName(String assetName) { this.assetName = assetName; this.assetNameProvided = true; }
    public boolean isAssetNameProvided() { return assetNameProvided; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; this.descriptionProvided = true; }
    public boolean isDescriptionProvided() { return descriptionProvided; }

    public List<String> getEquipmentCategories() { return equipmentCategories; }
    public void setEquipmentCategories(List<String> equipmentCategories) { this.equipmentCategories = equipmentCategories; this.equipmentCategoriesProvided = true; }
    public boolean isEquipmentCategoriesProvided() { return equipmentCategoriesProvided; }

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; this.ownerIdProvided = true; }
    public boolean isOwnerIdProvided() { return ownerIdProvided; }
}
