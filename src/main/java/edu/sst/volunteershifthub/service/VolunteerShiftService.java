package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.VolunteerShiftCreateRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftPatchRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftReplaceRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.entity.VolunteerShift;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class VolunteerShiftService {

    private final VolunteerShiftRepository volunteerShiftRepository;
    private final OrganizerProfileRepository organizerProfileRepository;

    public VolunteerShiftService(VolunteerShiftRepository volunteerShiftRepository, OrganizerProfileRepository organizerProfileRepository) {
        this.volunteerShiftRepository = volunteerShiftRepository;
        this.organizerProfileRepository = organizerProfileRepository;
    }

    @Transactional
    public VolunteerShiftResponse create(VolunteerShiftCreateRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body must not be null");
        }

        String shiftTitle = requireText(request.shiftTitle(), "shiftTitle", 150);
        String description = requireText(request.description(), "description", 1000);
        List<String> causeTags = normalizeTags(request.causeTags(), "causeTags");
        OrganizerProfile owner = getOwnerOrThrow(request.ownerId());

        VolunteerShift listing = new VolunteerShift(shiftTitle, description, causeTags, owner);
        return toResponse(volunteerShiftRepository.saveAndFlush(listing));
    }

    public List<VolunteerShiftResponse> findAll() {
        return volunteerShiftRepository.findAll().stream()
                .sorted(Comparator.comparing(VolunteerShift::getId))
                .map(this::toResponse)
                .toList();
    }

    public VolunteerShiftResponse findById(Long id) {
        return toResponse(getListingOrThrow(id));
    }

    @Transactional
    public VolunteerShiftResponse replace(Long id, VolunteerShiftReplaceRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body must not be null");
        }

        VolunteerShift existing = getListingOrThrow(id);

        String shiftTitle = requireText(request.shiftTitle(), "shiftTitle", 150);
        String description = requireText(request.description(), "description", 1000);
        List<String> causeTags = normalizeTags(request.causeTags(), "causeTags");
        OrganizerProfile owner = getOwnerOrThrow(request.ownerId());

        existing.setShiftTitle(shiftTitle);
        existing.setDescription(description);
        existing.setCauseTags(causeTags);
        existing.setOwner(owner);

        return toResponse(volunteerShiftRepository.saveAndFlush(existing));
    }

    @Transactional
    public VolunteerShiftResponse patch(Long id, VolunteerShiftPatchRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body must not be null");
        }

        VolunteerShift existing = getListingOrThrow(id);

        if (request.isShiftTitlePresent()) {
            existing.setShiftTitle(requireText(request.getShiftTitle(), "shiftTitle", 150));
        }

        if (request.isDescriptionPresent()) {
            existing.setDescription(requireText(request.getDescription(), "description", 1000));
        }

        if (request.isCauseTagsPresent()) {
            existing.setCauseTags(normalizeTags(request.getCauseTags(), "causeTags"));
        }

        if (request.isOwnerIdPresent()) {
            existing.setOwner(getOwnerOrThrow(request.getOwnerId()));
        }

        return toResponse(volunteerShiftRepository.saveAndFlush(existing));
    }

    public List<VolunteerShiftResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Query parameter 'tag' must not be blank");
        }

        return volunteerShiftRepository.findDistinctByTag(tag.trim()).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<VolunteerShiftResponse> findByOwnerId(Long ownerId) {
        if (ownerId == null || ownerId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId must be a positive number");
        }
        if (!organizerProfileRepository.existsById(ownerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "OrganizerProfile not found with id: " + ownerId
            );
        }

        return volunteerShiftRepository.findByOwner_Id(ownerId).stream()
                .sorted(Comparator.comparing(VolunteerShift::getId))
                .map(this::toResponse)
                .toList();
    }

    private VolunteerShift getListingOrThrow(Long id) {
        return volunteerShiftRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "VolunteerShift not found with id: " + id
                ));
    }

    private OrganizerProfile getOwnerOrThrow(Long ownerId) {
        if (ownerId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId must not be null");
        }
        if (ownerId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId must be a positive number");
        }
        return organizerProfileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "OrganizerProfile not found with id: " + ownerId
                ));
    }

    private String requireText(String value, String fieldName, int maxLength) {
        if (value == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must not be null");
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must not be blank");
        }
        if (trimmed.length() > maxLength) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " must not exceed " + maxLength + " characters"
            );
        }
        return trimmed;
    }

    private List<String> normalizeTags(List<String> tags, String fieldName) {
        if (tags == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must not be null");
        }
        if (tags.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " must contain at least one tag"
            );
        }

        List<String> normalized = new ArrayList<>();
        Set<String> seenLower = new HashSet<>();
        for (String tag : tags) {
            String trimmed = requireText(tag, fieldName + " element", 100);
            String lowered = trimmed.toLowerCase(Locale.ROOT);
            if (seenLower.add(lowered)) {
                normalized.add(trimmed);
            }
        }
        return normalized;
    }

    private VolunteerShiftResponse toResponse(VolunteerShift listing) {
        return new VolunteerShiftResponse(
                listing.getId(),
                listing.getShiftTitle(),
                listing.getDescription(),
                List.copyOf(listing.getCauseTags()),
                listing.getOwner().getId()
        );
    }
}
