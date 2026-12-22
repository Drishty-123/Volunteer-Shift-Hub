package edu.sst.volunteershifthub.controller;

import edu.sst.volunteershifthub.dto.OrganizerProfileCreateRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfilePatchRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileReplaceRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.service.OrganizerProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/profiles")
public class OrganizerProfileController {

    private final OrganizerProfileService organizerProfileService;

    public OrganizerProfileController(OrganizerProfileService organizerProfileService) {
        this.organizerProfileService = organizerProfileService;
    }

    @PostMapping
    public ResponseEntity<OrganizerProfileResponse> create(@Valid @RequestBody OrganizerProfileCreateRequest request) {
        OrganizerProfileResponse created = organizerProfileService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public List<OrganizerProfileResponse> findAll() {
        return organizerProfileService.findAll();
    }

    @GetMapping("/{id}")
    public OrganizerProfileResponse findById(@PathVariable Long id) {
        return organizerProfileService.findById(id);
    }

    @PutMapping("/{id}")
    public OrganizerProfileResponse replace(@PathVariable Long id, @Valid @RequestBody OrganizerProfileReplaceRequest request) {
        return organizerProfileService.replace(id, request);
    }

    @PatchMapping("/{id}")
    public OrganizerProfileResponse patch(@PathVariable Long id, @RequestBody OrganizerProfilePatchRequest request) {
        return organizerProfileService.patch(id, request);
    }

    @GetMapping("/search")
    public List<OrganizerProfileResponse> searchByTag(@RequestParam String tag) {
        return organizerProfileService.searchByTag(tag);
    }
}
