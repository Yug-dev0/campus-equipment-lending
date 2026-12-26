package edu.sst.campusequipmentlending.controller;

import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.service.EquipmentItemService;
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
@RequestMapping("/api/listings")
@Validated
public class EquipmentItemController {

    private final EquipmentItemService itemService;

    public EquipmentItemController(EquipmentItemService itemService) {
        this.itemService = itemService;
    }

    @PostMapping
    public ResponseEntity<EquipmentItemResponse> create(
            @Valid @RequestBody EquipmentItemCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(itemService.create(request));
    }

    @GetMapping
    public ResponseEntity<EquipmentItemPageResponse> findAll(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "page must be >= 0") Integer page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "size must be >= 1") @Max(value = 100, message = "size must be <= 100") Integer size
    ) {
        return ResponseEntity.ok(itemService.findAll(page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EquipmentItemResponse> findById(
            @PathVariable @Positive(message = "id must be a positive integer") Long id
    ) {
        return ResponseEntity.ok(itemService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EquipmentItemResponse> replace(
            @PathVariable @Positive(message = "id must be a positive integer") Long id,
            @Valid @RequestBody EquipmentItemReplaceRequest request
    ) {
        return ResponseEntity.ok(itemService.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<EquipmentItemResponse> patch(
            @PathVariable @Positive(message = "id must be a positive integer") Long id,
            @Valid @RequestBody EquipmentItemPatchRequest request
    ) {
        return ResponseEntity.ok(itemService.patch(id, request));
    }

    @GetMapping("/search")
    public ResponseEntity<EquipmentItemPageResponse> searchByTag(
            @RequestParam @NotBlank(message = "tag must not be blank") @TrimmedSize(min = 1, max = 40, message = "tag must be between 1 and 40 characters after trimming") String tag,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "page must be >= 0") Integer page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "size must be >= 1") @Max(value = 100, message = "size must be <= 100") Integer size
    ) {
        return ResponseEntity.ok(itemService.searchByTag(tag, page, size));
    }

    @GetMapping("/by-owner/{ownerId}")
    public ResponseEntity<EquipmentItemPageResponse> findByOwnerId(
            @PathVariable @Positive(message = "ownerId must be a positive integer") Long ownerId,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "page must be >= 0") Integer page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "size must be >= 1") @Max(value = 100, message = "size must be <= 100") Integer size
    ) {
        return ResponseEntity.ok(itemService.findByOwnerId(ownerId, page, size));
    }
}
