package edu.sst.campusequipmentlending.dto;

import edu.sst.campusequipmentlending.validation.TrimmedSize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public class EquipmentItemReplaceRequest {

    @NotBlank(message = "assetName is required and must not be blank")
    @TrimmedSize(min = 2, max = 100, message = "assetName must be between 2 and 100 characters after trimming")
    private String assetName;

    @NotBlank(message = "description is required and must not be blank")
    @TrimmedSize(min = 5, max = 1000, message = "description must be between 5 and 1000 characters after trimming")
    private String description;

    @NotNull(message = "equipmentCategories is required")
    @Size(max = 10, message = "equipmentCategories must contain at most 10 tags")
    private List<
            @NotBlank(message = "Each tag must not be blank")
            @TrimmedSize(min = 1, max = 40, message = "Each tag must be between 1 and 40 characters after trimming")
            String> equipmentCategories;

    @NotNull(message = "ownerId is required")
    @Positive(message = "ownerId must be a positive integer")
    private Long ownerId;

    public String getAssetName() { return assetName; }
    public void setAssetName(String assetName) { this.assetName = assetName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<String> getEquipmentCategories() { return equipmentCategories; }
    public void setEquipmentCategories(List<String> equipmentCategories) { this.equipmentCategories = equipmentCategories; }

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }
}
