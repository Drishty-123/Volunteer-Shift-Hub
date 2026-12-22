package edu.sst.volunteershifthub.dto;

import java.util.List;

public record VolunteerShiftResponse(
        Long id,
        String shiftTitle,
        String description,
        List<String> causeTags,
        Long ownerId
) {
}
