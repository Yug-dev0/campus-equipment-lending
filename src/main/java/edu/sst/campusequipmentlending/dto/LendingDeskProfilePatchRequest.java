package edu.sst.campusequipmentlending.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import edu.sst.campusequipmentlending.validation.TrimmedSize;
import edu.sst.campusequipmentlending.validation.ValidPatchNulls;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

@ValidPatchNulls
public class LendingDeskProfilePatchRequest implements ValidPatchNulls.PatchNullCheckable {

    @Pattern(regexp = ".*\\S.*", message = "deskName must not be blank")
    @TrimmedSize(min = 2, max = 100, message = "deskName must be between 2 and 100 characters after trimming")
    private String deskName;

    @Pattern(regexp = ".*\\S.*", message = "email must not be blank")
    @Email(message = "email must be a valid email address")
    @Size(max = 254, message = "email must be at most 254 characters")
    private String email;

    @Pattern(regexp = ".*\\S.*", message = "equipmentSummary must not be blank")
    @TrimmedSize(min = 5, max = 1000, message = "equipmentSummary must be between 5 and 1000 characters after trimming")
    private String equipmentSummary;

    @Size(max = 10, message = "supportedCategories must contain at most 10 tags")
    private List<
            @NotBlank(message = "Each tag must not be blank")
            @TrimmedSize(min = 1, max = 40, message = "Each tag must be between 1 and 40 characters after trimming")
            String> supportedCategories;

    @JsonIgnore
    private boolean deskNameProvided;
    @JsonIgnore
    private boolean emailProvided;
    @JsonIgnore
    private boolean equipmentSummaryProvided;
    @JsonIgnore
    private boolean supportedCategoriesProvided;

    @Override
    public List<String> findExplicitNullFields() {
        List<String> nulls = new ArrayList<>();
        if (deskNameProvided && deskName == null) nulls.add("deskName");
        if (emailProvided && email == null) nulls.add("email");
        if (equipmentSummaryProvided && equipmentSummary == null) nulls.add("equipmentSummary");
        if (supportedCategoriesProvided && supportedCategories == null) nulls.add("supportedCategories");
        return nulls;
    }

    public String getDeskName() { return deskName; }
    public void setDeskName(String deskName) { this.deskName = deskName; this.deskNameProvided = true; }
    public boolean isDeskNameProvided() { return deskNameProvided; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; this.emailProvided = true; }
    public boolean isEmailProvided() { return emailProvided; }

    public String getEquipmentSummary() { return equipmentSummary; }
    public void setEquipmentSummary(String equipmentSummary) { this.equipmentSummary = equipmentSummary; this.equipmentSummaryProvided = true; }
    public boolean isEquipmentSummaryProvided() { return equipmentSummaryProvided; }

    public List<String> getSupportedCategories() { return supportedCategories; }
    public void setSupportedCategories(List<String> supportedCategories) { this.supportedCategories = supportedCategories; this.supportedCategoriesProvided = true; }
    public boolean isSupportedCategoriesProvided() { return supportedCategoriesProvided; }
}
