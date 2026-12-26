package edu.sst.campusequipmentlending.dto;

import edu.sst.campusequipmentlending.validation.TrimmedSize;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public class LendingDeskProfileReplaceRequest {

    @NotBlank(message = "deskName is required and must not be blank")
    @TrimmedSize(min = 2, max = 100, message = "deskName must be between 2 and 100 characters after trimming")
    private String deskName;

    @NotBlank(message = "email is required and must not be blank")
    @Email(message = "email must be a valid email address")
    @Size(max = 254, message = "email must be at most 254 characters")
    private String email;

    @NotBlank(message = "equipmentSummary is required and must not be blank")
    @TrimmedSize(min = 5, max = 1000, message = "equipmentSummary must be between 5 and 1000 characters after trimming")
    private String equipmentSummary;

    @NotNull(message = "supportedCategories is required")
    @Size(max = 10, message = "supportedCategories must contain at most 10 tags")
    private List<
            @NotBlank(message = "Each tag must not be blank")
            @TrimmedSize(min = 1, max = 40, message = "Each tag must be between 1 and 40 characters after trimming")
            String> supportedCategories;

    public String getDeskName() { return deskName; }
    public void setDeskName(String deskName) { this.deskName = deskName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getEquipmentSummary() { return equipmentSummary; }
    public void setEquipmentSummary(String equipmentSummary) { this.equipmentSummary = equipmentSummary; }

    public List<String> getSupportedCategories() { return supportedCategories; }
    public void setSupportedCategories(List<String> supportedCategories) { this.supportedCategories = supportedCategories; }
}
