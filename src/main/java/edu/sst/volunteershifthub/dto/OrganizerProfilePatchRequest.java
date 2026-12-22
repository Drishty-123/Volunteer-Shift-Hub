package edu.sst.volunteershifthub.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;

import java.util.List;

/**
 * Partial update DTO for OrganizerProfile.
 * Tracks whether each JSON field was explicitly provided so omitted fields are preserved,
 * while explicit null values are detected and rejected with 400 Bad Request in the service layer.
 */
public class OrganizerProfilePatchRequest {

    private String organizationName;
    private boolean organizationNamePresent;

    private String email;
    private boolean emailPresent;

    private String mission;
    private boolean missionPresent;

    private List<String> causes;
    private boolean causesPresent;

    public OrganizerProfilePatchRequest() {
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public boolean isOrganizationNamePresent() {
        return organizationNamePresent;
    }

    @JsonSetter(value = "organizationName", nulls = Nulls.SET)
    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
        this.organizationNamePresent = true;
    }

    public String getEmail() {
        return email;
    }

    public boolean isEmailPresent() {
        return emailPresent;
    }

    @JsonSetter(value = "email", nulls = Nulls.SET)
    public void setEmail(String email) {
        this.email = email;
        this.emailPresent = true;
    }

    public String getMission() {
        return mission;
    }

    public boolean isMissionPresent() {
        return missionPresent;
    }

    @JsonSetter(value = "mission", nulls = Nulls.SET)
    public void setMission(String mission) {
        this.mission = mission;
        this.missionPresent = true;
    }

    public List<String> getCauses() {
        return causes;
    }

    public boolean isCausesPresent() {
        return causesPresent;
    }

    @JsonSetter(value = "causes", nulls = Nulls.SET)
    public void setCauses(List<String> causes) {
        this.causes = causes;
        this.causesPresent = true;
    }
}
