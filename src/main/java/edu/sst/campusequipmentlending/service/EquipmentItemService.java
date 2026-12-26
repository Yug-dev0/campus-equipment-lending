package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.exception.EquipmentItemNotFoundException;
import edu.sst.campusequipmentlending.exception.InvalidRequestException;
import edu.sst.campusequipmentlending.exception.LendingDeskProfileNotFoundException;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
            throw new InvalidRequestException("Request body is required");
        }
        String assetName = validateText(request.getAssetName(), "assetName", 2, 100);
        String description = validateText(request.getDescription(), "description", 5, 1000);
        List<String> tags = validateTags(request.getEquipmentCategories());
        validatePositiveId(request.getOwnerId(), "ownerId");

        LendingDeskProfile owner = profileRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new LendingDeskProfileNotFoundException("LendingDeskProfile not found: " + request.getOwnerId()));

        EquipmentItem item = new EquipmentItem();
        item.setAssetName(assetName);
        item.setDescription(description);
        item.setEquipmentCategories(tags);
        item.setOwner(owner);

        EquipmentItem saved = itemRepository.save(item);
        return EquipmentItemResponse.from(saved);
    }

    public EquipmentItemPageResponse findAll(int page, int size) {
        Pageable pageable = buildPageable(page, size);
        Page<EquipmentItem> pageData = itemRepository.findAll(pageable);
        return EquipmentItemPageResponse.from(pageData);
    }

    public EquipmentItemResponse findById(Long id) {
        validatePositiveId(id, "id");
        EquipmentItem item = itemRepository.findById(id)
                .orElseThrow(() -> new EquipmentItemNotFoundException("EquipmentItem not found: " + id));
        return EquipmentItemResponse.from(item);
    }

    @Transactional
    public EquipmentItemResponse replace(Long id, EquipmentItemReplaceRequest request) {
        validatePositiveId(id, "id");
        if (request == null) {
            throw new InvalidRequestException("Request body is required");
        }

        EquipmentItem item = itemRepository.findById(id)
                .orElseThrow(() -> new EquipmentItemNotFoundException("EquipmentItem not found: " + id));

        String assetName = validateText(request.getAssetName(), "assetName", 2, 100);
        String description = validateText(request.getDescription(), "description", 5, 1000);
        List<String> tags = validateTags(request.getEquipmentCategories());
        validatePositiveId(request.getOwnerId(), "ownerId");

        LendingDeskProfile owner = profileRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new LendingDeskProfileNotFoundException("LendingDeskProfile not found: " + request.getOwnerId()));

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
            throw new InvalidRequestException("Request body is required");
        }

        EquipmentItem item = itemRepository.findById(id)
                .orElseThrow(() -> new EquipmentItemNotFoundException("EquipmentItem not found: " + id));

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
                    .orElseThrow(() -> new LendingDeskProfileNotFoundException("LendingDeskProfile not found: " + request.getOwnerId()));
            item.setOwner(owner);
        }

        EquipmentItem saved = itemRepository.save(item);
        return EquipmentItemResponse.from(saved);
    }

    public EquipmentItemPageResponse searchByTag(String tag, int page, int size) {
        String cleanTag = validateText(tag, "tag", 1, 40);
        Pageable pageable = buildPageable(page, size);
        Page<EquipmentItem> pageData = itemRepository.findDistinctByTag(cleanTag, pageable);
        return EquipmentItemPageResponse.from(pageData);
    }

    public EquipmentItemPageResponse findByOwnerId(Long ownerId, int page, int size) {
        validatePositiveId(ownerId, "ownerId");
        Pageable pageable = buildPageable(page, size);
        if (!profileRepository.existsById(ownerId)) {
            throw new LendingDeskProfileNotFoundException("LendingDeskProfile not found: " + ownerId);
        }
        Page<EquipmentItem> pageData = itemRepository.findByOwner_Id(ownerId, pageable);
        return EquipmentItemPageResponse.from(pageData);
    }

    private Pageable buildPageable(int page, int size) {
        if (page < 0) {
            throw new InvalidRequestException("page must be greater than or equal to 0");
        }
        if (size < 1 || size > 100) {
            throw new InvalidRequestException("size must be between 1 and 100");
        }
        return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    }

    private void validatePositiveId(Long id, String field) {
        if (id == null || id <= 0) {
            throw new InvalidRequestException(field + " must be a positive integer");
        }
    }

    private String validateText(String raw, String field, int min, int max) {
        if (raw == null || raw.isBlank()) {
            throw new InvalidRequestException(field + " is required and must not be blank");
        }
        String trimmed = raw.trim();
        if (trimmed.length() < min || trimmed.length() > max) {
            throw new InvalidRequestException(field + " must be between " + min + " and " + max + " characters after trimming");
        }
        return trimmed;
    }

    private List<String> validateTags(List<String> rawTags) {
        if (rawTags == null) {
            throw new InvalidRequestException("equipmentCategories is required and must not be null");
        }
        if (rawTags.size() > 10) {
            throw new InvalidRequestException("equipmentCategories must contain at most 10 tags");
        }
        Map<String, String> unique = new LinkedHashMap<>();
        for (String tag : rawTags) {
            String clean = validateText(tag, "equipmentCategories element", 1, 40);
            unique.putIfAbsent(clean.toLowerCase(), clean);
        }
        return new ArrayList<>(unique.values());
    }
}
