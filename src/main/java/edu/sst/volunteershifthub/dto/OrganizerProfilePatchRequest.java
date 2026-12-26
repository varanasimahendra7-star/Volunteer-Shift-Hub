package edu.sst.volunteershifthub.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

@ValidPatch
public class OrganizerProfilePatchRequest implements PatchValidatable {

    @Size(min = 2, max = 100, message = "Organization name must be between 2 and 100 characters")
    private String organizationName;
    @JsonIgnore
    private boolean hasOrganizationName;

    @Email(message = "Contact email must be valid")
    @Pattern(regexp = ".*\\S.*", message = "Contact email cannot be blank")
    @Size(max = 254, message = "Contact email must be at most 254 characters")
    private String email;
    @JsonIgnore
    private boolean hasEmail;

    @Size(min = 5, max = 1000, message = "Mission must be between 5 and 1000 characters")
    private String mission;
    @JsonIgnore
    private boolean hasMission;

    @Size(max = 10, message = "At most 10 causes are allowed")
    private List<
            @NotBlank(message = "Cause cannot be blank")
            @Size(min = 1, max = 40, message = "Each cause must be between 1 and 40 characters")
            String> causes;
    @JsonIgnore
    private boolean hasCauses;

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = DtoUtils.trim(organizationName);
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
        this.mission = DtoUtils.trim(mission);
        this.hasMission = true;
    }

    public boolean hasMission() {
        return hasMission;
    }

    public List<String> getCauses() {
        return causes;
    }

    public void setCauses(List<String> causes) {
        this.causes = DtoUtils.trimList(causes);
        this.hasCauses = true;
    }

    public boolean hasCauses() {
        return hasCauses;
    }

    @Override
    @JsonIgnore
    public List<String> explicitNullFields() {
        List<String> nullFields = new ArrayList<>();
        if (hasOrganizationName && organizationName == null) {
            nullFields.add("organizationName");
        }
        if (hasEmail && email == null) {
            nullFields.add("email");
        }
        if (hasMission && mission == null) {
            nullFields.add("mission");
        }
        if (hasCauses && causes == null) {
            nullFields.add("causes");
        }
        return nullFields;
    }
}
