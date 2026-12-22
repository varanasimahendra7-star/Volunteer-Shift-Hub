package edu.sst.volunteershifthub.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

public class VolunteerShiftPatchRequest {

    private String title;
    @JsonIgnore
    private boolean hasTitle;

    private String description;
    @JsonIgnore
    private boolean hasDescription;

    private List<String> causeTags;
    @JsonIgnore
    private boolean hasCauseTags;

    private Long organizerId;
    @JsonIgnore
    private boolean hasOrganizerId;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        this.hasTitle = true;
    }

    public boolean hasTitle() {
        return hasTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.hasDescription = true;
    }

    public boolean hasDescription() {
        return hasDescription;
    }

    public List<String> getCauseTags() {
        return causeTags;
    }

    public void setCauseTags(List<String> causeTags) {
        this.causeTags = causeTags;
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
}
