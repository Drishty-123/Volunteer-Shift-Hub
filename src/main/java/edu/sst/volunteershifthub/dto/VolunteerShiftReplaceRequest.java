package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record VolunteerShiftReplaceRequest(
        @NotBlank(message = "shiftTitle must not be blank")
        @Size(max = 150, message = "shiftTitle must not exceed 150 characters")
        String shiftTitle,

        @NotBlank(message = "description must not be blank")
        @Size(max = 1000, message = "description must not exceed 1000 characters")
        String description,

        @NotNull(message = "causeTags must not be null")
        @NotEmpty(message = "causeTags must contain at least one tag")
        List<@NotBlank(message = "tag must not be blank") @Size(max = 100, message = "tag must not exceed 100 characters") String> causeTags,

        @NotNull(message = "ownerId must not be null")
        @Positive(message = "ownerId must be a positive number")
        Long ownerId
) {
}
