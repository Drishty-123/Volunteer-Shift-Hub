package edu.sst.volunteershifthub.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;

import java.util.List;

/**
 * Partial update DTO for VolunteerShift.
 * Tracks whether each JSON field was explicitly provided so omitted fields are preserved,
 * while explicit null values are detected and rejected with 400 Bad Request in the service layer.
 */
public class VolunteerShiftPatchRequest {

    private String shiftTitle;
    private boolean shiftTitlePresent;

    private String description;
    private boolean descriptionPresent;

    private List<String> causeTags;
    private boolean causeTagsPresent;

    private Long ownerId;
    private boolean ownerIdPresent;

    public VolunteerShiftPatchRequest() {
    }

    public String getShiftTitle() {
        return shiftTitle;
    }

    public boolean isShiftTitlePresent() {
        return shiftTitlePresent;
    }

    @JsonSetter(value = "shiftTitle", nulls = Nulls.SET)
    public void setShiftTitle(String shiftTitle) {
        this.shiftTitle = shiftTitle;
        this.shiftTitlePresent = true;
    }

    public String getDescription() {
        return description;
    }

    public boolean isDescriptionPresent() {
        return descriptionPresent;
    }

    @JsonSetter(value = "description", nulls = Nulls.SET)
    public void setDescription(String description) {
        this.description = description;
        this.descriptionPresent = true;
    }

    public List<String> getCauseTags() {
        return causeTags;
    }

    public boolean isCauseTagsPresent() {
        return causeTagsPresent;
    }

    @JsonSetter(value = "causeTags", nulls = Nulls.SET)
    public void setCauseTags(List<String> causeTags) {
        this.causeTags = causeTags;
        this.causeTagsPresent = true;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public boolean isOwnerIdPresent() {
        return ownerIdPresent;
    }

    @JsonSetter(value = "ownerId", nulls = Nulls.SET)
    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdPresent = true;
    }
}
