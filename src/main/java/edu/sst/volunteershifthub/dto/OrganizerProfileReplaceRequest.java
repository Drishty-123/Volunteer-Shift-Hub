package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record OrganizerProfileReplaceRequest(
        @NotBlank(message = "organizationName must not be blank")
        @Size(max = 150, message = "organizationName must not exceed 150 characters")
        String organizationName,

        @NotBlank(message = "email must not be blank")
        @Email(message = "email must be a valid email address")
        @Size(max = 255, message = "email must not exceed 255 characters")
        String email,

        @NotBlank(message = "mission must not be blank")
        @Size(max = 1000, message = "mission must not exceed 1000 characters")
        String mission,

        @NotNull(message = "causes must not be null")
        @NotEmpty(message = "causes must contain at least one tag")
        List<@NotBlank(message = "tag must not be blank") @Size(max = 100, message = "tag must not exceed 100 characters") String> causes
) {
}
