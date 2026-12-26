package edu.sst.campusequipmentlending.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

public class LendingDeskProfilePatchRequest {

    private String deskName;
    private String email;
    private String equipmentSummary;
    private List<String> supportedCategories;

    @JsonIgnore
    private boolean deskNameProvided;
    @JsonIgnore
    private boolean emailProvided;
    @JsonIgnore
    private boolean equipmentSummaryProvided;
    @JsonIgnore
    private boolean supportedCategoriesProvided;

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
