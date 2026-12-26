package edu.sst.volunteershifthub.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

@ValidPatch
public class VolunteerShiftPatchRequest implements PatchValidatable {

    @Size(min = 2, max = 100, message = "Shift title must be between 2 and 100 characters")
    private String title;
    @JsonIgnore
    private boolean hasTitle;

    @Size(min = 5, max = 1000, message = "Shift description must be between 5 and 1000 characters")
    private String description;
    @JsonIgnore
    private boolean hasDescription;

    @Size(max = 10, message = "At most 10 cause tags are allowed")
    private List<
            @NotBlank(message = "Cause tag cannot be blank")
            @Size(min = 1, max = 40, message = "Each cause tag must be between 1 and 40 characters")
            String> causeTags;
    @JsonIgnore
    private boolean hasCauseTags;

    @Positive(message = "Organizer ID must be positive")
    private Long organizerId;
    @JsonIgnore
    private boolean hasOrganizerId;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = DtoUtils.trim(title);
        this.hasTitle = true;
    }

    public boolean hasTitle() {
        return hasTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = DtoUtils.trim(description);
        this.hasDescription = true;
    }

    public boolean hasDescription() {
        return hasDescription;
    }

    public List<String> getCauseTags() {
        return causeTags;
    }

    public void setCauseTags(List<String> causeTags) {
        this.causeTags = DtoUtils.trimList(causeTags);
        this.hasCauseTags = true;
    }

    public boolean hasCauseTags() {
        return hasCauseTags;
    }

    public Long getOrganizerId() {
        return organizerId;
    }

    public void setOrganizerId(Long organizerId) {
        this.organizerId = organizerId;
        this.hasOrganizerId = true;
    }

    public boolean hasOrganizerId() {
        return hasOrganizerId;
    }

    @Override
    @JsonIgnore
    public List<String> explicitNullFields() {
        List<String> nullFields = new ArrayList<>();
        if (hasTitle && title == null) {
            nullFields.add("title");
        }
        if (hasDescription && description == null) {
            nullFields.add("description");
        }
        if (hasCauseTags && causeTags == null) {
            nullFields.add("causeTags");
        }
        if (hasOrganizerId && organizerId == null) {
            nullFields.add("organizerId");
        }
        return nullFields;
    }
}
