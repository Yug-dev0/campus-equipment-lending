package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.regex.Pattern;

@Service
@Transactional(readOnly = true)
public class LendingDeskProfileService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final LendingDeskProfileRepository profileRepository;

    public LendingDeskProfileService(LendingDeskProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Transactional
    public LendingDeskProfileResponse create(LendingDeskProfileCreateRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        String deskName = validateText(request.getDeskName(), "deskName", 2, 100);
        String email = validateEmail(request.getEmail());
        String summary = validateText(request.getEquipmentSummary(), "equipmentSummary", 5, 1000);
        List<String> tags = validateTags(request.getSupportedCategories());

        if (profileRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists: " + email);
        }

        LendingDeskProfile profile = new LendingDeskProfile();
        profile.setDeskName(deskName);
        profile.setEmail(email);
        profile.setEquipmentSummary(summary);
        profile.setSupportedCategories(tags);

        LendingDeskProfile saved = profileRepository.save(profile);
        return LendingDeskProfileResponse.from(saved);
    }

    public List<LendingDeskProfileResponse> findAll() {
        return profileRepository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
                .map(LendingDeskProfileResponse::from)
                .toList();
    }

    public LendingDeskProfileResponse findById(Long id) {
        validatePositiveId(id, "id");
        LendingDeskProfile profile = profileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "LendingDeskProfile not found: " + id));
        return LendingDeskProfileResponse.from(profile);
    }

    @Transactional
    public LendingDeskProfileResponse replace(Long id, LendingDeskProfileReplaceRequest request) {
        validatePositiveId(id, "id");
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }

        LendingDeskProfile profile = profileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "LendingDeskProfile not found: " + id));

        String deskName = validateText(request.getDeskName(), "deskName", 2, 100);
        String email = validateEmail(request.getEmail());
        String summary = validateText(request.getEquipmentSummary(), "equipmentSummary", 5, 1000);
        List<String> tags = validateTags(request.getSupportedCategories());

        ensureEmailAvailable(email, id);

        profile.setDeskName(deskName);
        profile.setEmail(email);
        profile.setEquipmentSummary(summary);
        profile.setSupportedCategories(tags);

        LendingDeskProfile saved = profileRepository.save(profile);
        return LendingDeskProfileResponse.from(saved);
    }

    @Transactional
    public LendingDeskProfileResponse patch(Long id, LendingDeskProfilePatchRequest request) {
        validatePositiveId(id, "id");
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }

        LendingDeskProfile profile = profileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "LendingDeskProfile not found: " + id));

        if (request.isDeskNameProvided()) {
            profile.setDeskName(validateText(request.getDeskName(), "deskName", 2, 100));
        }
        if (request.isEmailProvided()) {
            String email = validateEmail(request.getEmail());
            ensureEmailAvailable(email, id);
            profile.setEmail(email);
        }
        if (request.isEquipmentSummaryProvided()) {
            profile.setEquipmentSummary(validateText(request.getEquipmentSummary(), "equipmentSummary", 5, 1000));
        }
        if (request.isSupportedCategoriesProvided()) {
            profile.setSupportedCategories(validateTags(request.getSupportedCategories()));
        }

        LendingDeskProfile saved = profileRepository.save(profile);
        return LendingDeskProfileResponse.from(saved);
    }

    public List<LendingDeskProfileResponse> searchByTag(String tag) {
        String cleanTag = validateText(tag, "tag", 1, 40);
        return profileRepository.findDistinctByTag(cleanTag).stream()
                .map(LendingDeskProfileResponse::from)
                .toList();
    }

    private void ensureEmailAvailable(String email, Long currentId) {
        profileRepository.findByEmailIgnoreCase(email)
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists: " + email);
                });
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

    private String validateEmail(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email is required and must not be blank");
        }
        String trimmed = raw.trim().toLowerCase();
        if (trimmed.length() > 254 || !EMAIL_PATTERN.matcher(trimmed).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email must be a valid email address up to 254 characters");
        }
        return trimmed;
    }

    private List<String> validateTags(List<String> rawTags) {
        if (rawTags == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "supportedCategories must not be null (pass [] for empty)");
        }
        if (rawTags.size() > 10) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "supportedCategories cannot exceed 10 tags");
        }
        Map<String, String> unique = new LinkedHashMap<>();
        for (String tag : rawTags) {
            String clean = validateText(tag, "supportedCategories element", 1, 40);
            unique.putIfAbsent(clean.toLowerCase(), clean);
        }
        return new ArrayList<>(unique.values());
    }
}
