package edu.sst.volunteershifthub.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.Email;

import java.util.List;

public class OrganizerProfilePatchRequest {

    private String organizationName;
    @JsonIgnore
    private boolean hasOrganizationName;

    @Email(message = "Contact email must be valid")
    private String email;
    @JsonIgnore
    private boolean hasEmail;

    private String mission;
    @JsonIgnore
    private boolean hasMission;

    private List<String> causes;
    @JsonIgnore
    private boolean hasCauses;

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
        this.hasOrganizationName = true;
    }

    public boolean hasOrganizationName() {
        return hasOrganizationName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.hasEmail = true;
    }

    public boolean hasEmail() {
        return hasEmail;
    }

    public String getMission() {
        return mission;
    }

    public void setMission(String mission) {
        this.mission = mission;
        this.hasMission = true;
    }

    public boolean hasMission() {
        return hasMission;
    }

    public List<String> getCauses() {
        return causes;
    }

    public void setCauses(List<String> causes) {
        this.causes = causes;
        this.hasCauses = true;
    }

    public boolean hasCauses() {
        return hasCauses;
    }
}
