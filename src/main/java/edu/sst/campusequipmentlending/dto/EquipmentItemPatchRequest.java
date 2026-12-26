package edu.sst.campusequipmentlending.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import edu.sst.campusequipmentlending.validation.TrimmedSize;
import edu.sst.campusequipmentlending.validation.ValidPatchNulls;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

@ValidPatchNulls
public class EquipmentItemPatchRequest implements ValidPatchNulls.PatchNullCheckable {

    @Pattern(regexp = ".*\\S.*", message = "assetName must not be blank")
    @TrimmedSize(min = 2, max = 100, message = "assetName must be between 2 and 100 characters after trimming")
    private String assetName;

    @Pattern(regexp = ".*\\S.*", message = "description must not be blank")
    @TrimmedSize(min = 5, max = 1000, message = "description must be between 5 and 1000 characters after trimming")
    private String description;

    @Size(max = 10, message = "equipmentCategories must contain at most 10 tags")
    private List<
            @NotBlank(message = "Each tag must not be blank")
            @TrimmedSize(min = 1, max = 40, message = "Each tag must be between 1 and 40 characters after trimming")
            String> equipmentCategories;

    @Positive(message = "ownerId must be a positive integer")
    private Long ownerId;

    @JsonIgnore
    private boolean assetNameProvided;
    @JsonIgnore
    private boolean descriptionProvided;
    @JsonIgnore
    private boolean equipmentCategoriesProvided;
    @JsonIgnore
    private boolean ownerIdProvided;

    @Override
    public List<String> findExplicitNullFields() {
        List<String> nulls = new ArrayList<>();
        if (assetNameProvided && assetName == null) nulls.add("assetName");
        if (descriptionProvided && description == null) nulls.add("description");
        if (equipmentCategoriesProvided && equipmentCategories == null) nulls.add("equipmentCategories");
        if (ownerIdProvided && ownerId == null) nulls.add("ownerId");
        return nulls;
    }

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
