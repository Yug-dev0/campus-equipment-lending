package edu.sst.campusequipmentlending.controller;

import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.service.LendingDeskProfileService;
import edu.sst.campusequipmentlending.validation.TrimmedSize;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profiles")
@Validated
public class LendingDeskProfileController {

    private final LendingDeskProfileService profileService;

    public LendingDeskProfileController(LendingDeskProfileService profileService) {
        this.profileService = profileService;
    }

    @PostMapping
    public ResponseEntity<LendingDeskProfileResponse> create(
            @Valid @RequestBody LendingDeskProfileCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(profileService.create(request));
    }

    @GetMapping
    public ResponseEntity<LendingDeskProfilePageResponse> findAll(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "page must be >= 0") Integer page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "size must be >= 1") @Max(value = 100, message = "size must be <= 100") Integer size
    ) {
        return ResponseEntity.ok(profileService.findAll(page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LendingDeskProfileResponse> findById(
            @PathVariable @Positive(message = "id must be a positive integer") Long id
    ) {
        return ResponseEntity.ok(profileService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LendingDeskProfileResponse> replace(
            @PathVariable @Positive(message = "id must be a positive integer") Long id,
            @Valid @RequestBody LendingDeskProfileReplaceRequest request
    ) {
        return ResponseEntity.ok(profileService.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<LendingDeskProfileResponse> patch(
            @PathVariable @Positive(message = "id must be a positive integer") Long id,
            @Valid @RequestBody LendingDeskProfilePatchRequest request
    ) {
        return ResponseEntity.ok(profileService.patch(id, request));
    }

    @GetMapping("/search")
    public ResponseEntity<LendingDeskProfilePageResponse> searchByTag(
            @RequestParam @NotBlank(message = "tag must not be blank") @TrimmedSize(min = 1, max = 40, message = "tag must be between 1 and 40 characters after trimming") String tag,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "page must be >= 0") Integer page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "size must be >= 1") @Max(value = 100, message = "size must be <= 100") Integer size
    ) {
        return ResponseEntity.ok(profileService.searchByTag(tag, page, size));
    }
}
