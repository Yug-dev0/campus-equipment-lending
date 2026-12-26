package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
@Transactional(readOnly = true)
public class EquipmentItemService {

    private final EquipmentItemRepository itemRepository;
    private final LendingDeskProfileRepository profileRepository;

    public EquipmentItemService(
            EquipmentItemRepository itemRepository,
            LendingDeskProfileRepository profileRepository
    ) {
        this.itemRepository = itemRepository;
        this.profileRepository = profileRepository;
    }

    @Transactional
    public EquipmentItemResponse create(EquipmentItemCreateRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        String assetName = validateText(request.getAssetName(), "assetName", 2, 100);
        String description = validateText(request.getDescription(), "description", 5, 1000);
        List<String> tags = validateTags(request.getEquipmentCategories());
        validatePositiveId(request.getOwnerId(), "ownerId");

        LendingDeskProfile owner = profileRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "LendingDeskProfile not found: " + request.getOwnerId()));

        EquipmentItem item = new EquipmentItem();
        item.setAssetName(assetName);
        item.setDescription(description);
        item.setEquipmentCategories(tags);
        item.setOwner(owner);

        EquipmentItem saved = itemRepository.save(item);
        return EquipmentItemResponse.from(saved);
    }

    public List<EquipmentItemResponse> findAll() {
        return itemRepository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
                .map(EquipmentItemResponse::from)
                .toList();
    }

    public EquipmentItemResponse findById(Long id) {
        validatePositiveId(id, "id");
        EquipmentItem item = itemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "EquipmentItem not found: " + id));
        return EquipmentItemResponse.from(item);
    }

    @Transactional
    public EquipmentItemResponse replace(Long id, EquipmentItemReplaceRequest request) {
        validatePositiveId(id, "id");
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }

        EquipmentItem item = itemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "EquipmentItem not found: " + id));

        String assetName = validateText(request.getAssetName(), "assetName", 2, 100);
        String description = validateText(request.getDescription(), "description", 5, 1000);
        List<String> tags = validateTags(request.getEquipmentCategories());
        validatePositiveId(request.getOwnerId(), "ownerId");

        LendingDeskProfile owner = profileRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "LendingDeskProfile not found: " + request.getOwnerId()));

        item.setAssetName(assetName);
        item.setDescription(description);
        item.setEquipmentCategories(tags);
        item.setOwner(owner);

        EquipmentItem saved = itemRepository.save(item);
        return EquipmentItemResponse.from(saved);
    }

    @Transactional
    public EquipmentItemResponse patch(Long id, EquipmentItemPatchRequest request) {
        validatePositiveId(id, "id");
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }

        EquipmentItem item = itemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "EquipmentItem not found: " + id));

        if (request.isAssetNameProvided()) {
            item.setAssetName(validateText(request.getAssetName(), "assetName", 2, 100));
        }
        if (request.isDescriptionProvided()) {
            item.setDescription(validateText(request.getDescription(), "description", 5, 1000));
        }
        if (request.isEquipmentCategoriesProvided()) {
            item.setEquipmentCategories(validateTags(request.getEquipmentCategories()));
        }
        if (request.isOwnerIdProvided()) {
            validatePositiveId(request.getOwnerId(), "ownerId");
            LendingDeskProfile owner = profileRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "LendingDeskProfile not found: " + request.getOwnerId()));
            item.setOwner(owner);
        }

        EquipmentItem saved = itemRepository.save(item);
        return EquipmentItemResponse.from(saved);
    }

    public List<EquipmentItemResponse> searchByTag(String tag) {
        String cleanTag = validateText(tag, "tag", 1, 40);
        return itemRepository.findDistinctByTag(cleanTag).stream()
                .map(EquipmentItemResponse::from)
                .toList();
    }

    public List<EquipmentItemResponse> findByOwnerId(Long ownerId) {
        validatePositiveId(ownerId, "ownerId");
        if (!profileRepository.existsById(ownerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "LendingDeskProfile not found: " + ownerId);
        }
        return itemRepository.findByOwner_Id(ownerId).stream()
                .map(EquipmentItemResponse::from)
                .toList();
    }

    private void validatePositiveId(Long id, String field) {
        if (id == null || id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " must be a positive integer");
        }
    }

    private String validateText(String raw, String field, int min, int max) {
        if (raw == null || raw.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " is required and must not be blank");
        }
        String trimmed = raw.trim();
        if (trimmed.length() < min || trimmed.length() > max) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " must be between " + min + " and " + max + " characters");
        }
        return trimmed;
    }

    private List<String> validateTags(List<String> rawTags) {
        if (rawTags == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "equipmentCategories must not be null (pass [] for empty)");
        }
        if (rawTags.size() > 10) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "equipmentCategories cannot exceed 10 tags");
        }
        Map<String, String> unique = new LinkedHashMap<>();
        for (String tag : rawTags) {
            String clean = validateText(tag, "equipmentCategories element", 1, 40);
            unique.putIfAbsent(clean.toLowerCase(), clean);
        }
        return new ArrayList<>(unique.values());
    }
}
