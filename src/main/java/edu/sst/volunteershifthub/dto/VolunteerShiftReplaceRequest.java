package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record VolunteerShiftReplaceRequest(
        @NotBlank(message = "Shift title is required")
        @Size(min = 2, max = 100, message = "Shift title must be between 2 and 100 characters")
        String title,

        @NotBlank(message = "Shift description is required")
        @Size(min = 5, max = 1000, message = "Shift description must be between 5 and 1000 characters")
        String description,

        @NotNull(message = "Cause tags list is required")
        @Size(max = 10, message = "At most 10 cause tags are allowed")
        List<
                @NotBlank(message = "Cause tag cannot be blank")
                @Size(min = 1, max = 40, message = "Each cause tag must be between 1 and 40 characters")
                String> causeTags,

        @NotNull(message = "Organizer ID is required")
        @Positive(message = "Organizer ID must be positive")
        Long organizerId
) {
    public VolunteerShiftReplaceRequest {
        title = DtoUtils.trim(title);
        description = DtoUtils.trim(description);
        causeTags = DtoUtils.trimList(causeTags);
    }
}
