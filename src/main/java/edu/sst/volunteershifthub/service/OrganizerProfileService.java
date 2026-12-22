package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.OrganizerProfileCreateRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfilePatchRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileReplaceRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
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
public class OrganizerProfileService {

    private final OrganizerProfileRepository organizerProfileRepository;

    public OrganizerProfileService(OrganizerProfileRepository organizerProfileRepository) {
        this.organizerProfileRepository = organizerProfileRepository;
    }

    @Transactional
    public OrganizerProfileResponse create(OrganizerProfileCreateRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body must not be null");
        }

        String organizationName = requireText(request.organizationName(), "organizationName", 150);
        String email = normalizeAndCheckUniqueEmail(request.email(), null);
        String mission = requireText(request.mission(), "mission", 1000);
        List<String> causes = normalizeTags(request.causes(), "causes");

        OrganizerProfile profile = new OrganizerProfile(organizationName, email, mission, causes);
        return toResponse(saveHandlingConflict(profile, email));
    }

    public List<OrganizerProfileResponse> findAll() {
        return organizerProfileRepository.findAll().stream()
                .sorted(Comparator.comparing(OrganizerProfile::getId))
                .map(this::toResponse)
                .toList();
    }

    public OrganizerProfileResponse findById(Long id) {
        return toResponse(getProfileOrThrow(id));
    }

    @Transactional
    public OrganizerProfileResponse replace(Long id, OrganizerProfileReplaceRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body must not be null");
        }

        OrganizerProfile existing = getProfileOrThrow(id);

        String organizationName = requireText(request.organizationName(), "organizationName", 150);
        String email = normalizeAndCheckUniqueEmail(request.email(), existing.getId());
        String mission = requireText(request.mission(), "mission", 1000);
        List<String> causes = normalizeTags(request.causes(), "causes");

        existing.setOrganizationName(organizationName);
        existing.setEmail(email);
        existing.setMission(mission);
        existing.setCauses(causes);

        return toResponse(saveHandlingConflict(existing, email));
    }

    @Transactional
    public OrganizerProfileResponse patch(Long id, OrganizerProfilePatchRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body must not be null");
        }

        OrganizerProfile existing = getProfileOrThrow(id);
        String updatedEmail = existing.getEmail();

        if (request.isOrganizationNamePresent()) {
            existing.setOrganizationName(requireText(request.getOrganizationName(), "organizationName", 150));
        }

        if (request.isEmailPresent()) {
            updatedEmail = normalizeAndCheckUniqueEmail(request.getEmail(), existing.getId());
            existing.setEmail(updatedEmail);
        }

        if (request.isMissionPresent()) {
            existing.setMission(requireText(request.getMission(), "mission", 1000));
        }

        if (request.isCausesPresent()) {
            existing.setCauses(normalizeTags(request.getCauses(), "causes"));
        }

        return toResponse(saveHandlingConflict(existing, updatedEmail));
    }

    public List<OrganizerProfileResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Query parameter 'tag' must not be blank");
        }

        return organizerProfileRepository.findDistinctByTag(tag.trim()).stream()
                .map(this::toResponse)
                .toList();
    }

    private OrganizerProfile saveHandlingConflict(OrganizerProfile entity, String email) {
        try {
            return organizerProfileRepository.saveAndFlush(entity);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A OrganizerProfile with contact email '" + email + "' already exists",
                    ex
            );
        }
    }

    private OrganizerProfile getProfileOrThrow(Long id) {
        return organizerProfileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "OrganizerProfile not found with id: " + id
                ));
    }

    private String normalizeAndCheckUniqueEmail(String rawEmail, Long currentProfileId) {
        String email = requireText(rawEmail, "email", 255).toLowerCase(Locale.ROOT);
        int atIndex = email.indexOf('@');
        if (atIndex <= 0 || atIndex != email.lastIndexOf('@') || atIndex == email.length() - 1 || email.contains(" ")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email must be a valid email address");
        }

        organizerProfileRepository.findByEmailIgnoreCase(email).ifPresent(conflict -> {
            if (currentProfileId == null || !conflict.getId().equals(currentProfileId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "A OrganizerProfile with contact email '" + email + "' already exists"
                );
            }
        });

        return email;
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

    private OrganizerProfileResponse toResponse(OrganizerProfile profile) {
        return new OrganizerProfileResponse(
                profile.getId(),
                profile.getOrganizationName(),
                profile.getEmail(),
                profile.getMission(),
                List.copyOf(profile.getCauses())
        );
    }
}
