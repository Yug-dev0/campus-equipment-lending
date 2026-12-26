package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.exception.DuplicateLendingDeskProfileEmailException;
import edu.sst.campusequipmentlending.exception.InvalidRequestException;
import edu.sst.campusequipmentlending.exception.LendingDeskProfileNotFoundException;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
            throw new InvalidRequestException("Request body is required");
        }
        String deskName = validateText(request.getDeskName(), "deskName", 2, 100);
        String email = validateEmail(request.getEmail());
        String summary = validateText(request.getEquipmentSummary(), "equipmentSummary", 5, 1000);
        List<String> tags = validateTags(request.getSupportedCategories());

        if (profileRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new DuplicateLendingDeskProfileEmailException("Contact email already belongs to another profile: " + email);
        }

        LendingDeskProfile profile = new LendingDeskProfile();
        profile.setDeskName(deskName);
        profile.setEmail(email);
        profile.setEquipmentSummary(summary);
        profile.setSupportedCategories(tags);

        return saveWithDuplicateCheck(profile, email);
    }

    public LendingDeskProfilePageResponse findAll(int page, int size) {
        Pageable pageable = buildPageable(page, size);
        Page<LendingDeskProfile> pageData = profileRepository.findAll(pageable);
        return LendingDeskProfilePageResponse.from(pageData);
    }

    public LendingDeskProfileResponse findById(Long id) {
        validatePositiveId(id, "id");
        LendingDeskProfile profile = profileRepository.findById(id)
                .orElseThrow(() -> new LendingDeskProfileNotFoundException("LendingDeskProfile not found: " + id));
        return LendingDeskProfileResponse.from(profile);
    }

    @Transactional
    public LendingDeskProfileResponse replace(Long id, LendingDeskProfileReplaceRequest request) {
        validatePositiveId(id, "id");
        if (request == null) {
            throw new InvalidRequestException("Request body is required");
        }

        LendingDeskProfile profile = profileRepository.findById(id)
                .orElseThrow(() -> new LendingDeskProfileNotFoundException("LendingDeskProfile not found: " + id));

        String deskName = validateText(request.getDeskName(), "deskName", 2, 100);
        String email = validateEmail(request.getEmail());
        String summary = validateText(request.getEquipmentSummary(), "equipmentSummary", 5, 1000);
        List<String> tags = validateTags(request.getSupportedCategories());

        ensureEmailAvailable(email, id);

        profile.setDeskName(deskName);
        profile.setEmail(email);
        profile.setEquipmentSummary(summary);
        profile.setSupportedCategories(tags);

        return saveWithDuplicateCheck(profile, email);
    }

    @Transactional
    public LendingDeskProfileResponse patch(Long id, LendingDeskProfilePatchRequest request) {
        validatePositiveId(id, "id");
        if (request == null) {
            throw new InvalidRequestException("Request body is required");
        }

        LendingDeskProfile profile = profileRepository.findById(id)
                .orElseThrow(() -> new LendingDeskProfileNotFoundException("LendingDeskProfile not found: " + id));

        if (request.isDeskNameProvided()) {
            profile.setDeskName(validateText(request.getDeskName(), "deskName", 2, 100));
        }
        String emailForError = profile.getEmail();
        if (request.isEmailProvided()) {
            String email = validateEmail(request.getEmail());
            ensureEmailAvailable(email, id);
            profile.setEmail(email);
            emailForError = email;
        }
        if (request.isEquipmentSummaryProvided()) {
            profile.setEquipmentSummary(validateText(request.getEquipmentSummary(), "equipmentSummary", 5, 1000));
        }
        if (request.isSupportedCategoriesProvided()) {
            profile.setSupportedCategories(validateTags(request.getSupportedCategories()));
        }

        return saveWithDuplicateCheck(profile, emailForError);
    }

    public LendingDeskProfilePageResponse searchByTag(String tag, int page, int size) {
        String cleanTag = validateText(tag, "tag", 1, 40);
        Pageable pageable = buildPageable(page, size);
        Page<LendingDeskProfile> pageData = profileRepository.findDistinctByTag(cleanTag, pageable);
        return LendingDeskProfilePageResponse.from(pageData);
    }

    private LendingDeskProfileResponse saveWithDuplicateCheck(LendingDeskProfile profile, String email) {
        try {
            LendingDeskProfile saved = profileRepository.saveAndFlush(profile);
            return LendingDeskProfileResponse.from(saved);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateLendingDeskProfileEmailException("Contact email already belongs to another profile: " + email);
        }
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

    private void ensureEmailAvailable(String email, Long currentId) {
        profileRepository.findByEmailIgnoreCase(email)
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new DuplicateLendingDeskProfileEmailException("Contact email already belongs to another profile: " + email);
                });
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

    private String validateEmail(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new InvalidRequestException("email is required and must not be blank");
        }
        String trimmed = raw.trim().toLowerCase();
        if (trimmed.length() > 254 || !EMAIL_PATTERN.matcher(trimmed).matches()) {
            throw new InvalidRequestException("email must be a valid email address at most 254 characters");
        }
        return trimmed;
    }

    private List<String> validateTags(List<String> rawTags) {
        if (rawTags == null) {
            throw new InvalidRequestException("supportedCategories is required and must not be null");
        }
        if (rawTags.size() > 10) {
            throw new InvalidRequestException("supportedCategories must contain at most 10 tags");
        }
        Map<String, String> unique = new LinkedHashMap<>();
        for (String tag : rawTags) {
            String clean = validateText(tag, "supportedCategories element", 1, 40);
            unique.putIfAbsent(clean.toLowerCase(), clean);
        }
        return new ArrayList<>(unique.values());
    }
}
