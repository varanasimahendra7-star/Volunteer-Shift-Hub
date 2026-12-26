package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.OrganizerProfileCreateRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfilePageResponse;
import edu.sst.volunteershifthub.dto.OrganizerProfilePatchRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileReplaceRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.exception.DuplicateOrganizerProfileEmailException;
import edu.sst.volunteershifthub.exception.InvalidRequestException;
import edu.sst.volunteershifthub.exception.OrganizerProfileNotFoundException;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;

@Service
public class OrganizerProfileService {

    private final OrganizerProfileRepository profileRepository;

    public OrganizerProfileService(OrganizerProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Transactional
    public OrganizerProfileResponse create(OrganizerProfileCreateRequest request) {
        String name = FieldUtils.requireText(request.organizationName(), "organizationName", 2, 100);
        String email = FieldUtils.requireEmail(request.email());
        String mission = FieldUtils.requireText(request.mission(), "mission", 5, 1000);
        var causes = FieldUtils.normalizeTags(request.causes(), "causes");

        checkEmailUnique(email, null);

        OrganizerProfile profile = new OrganizerProfile(name, email, mission, causes);
        return saveAndMap(profile, email);
    }

    @Transactional(readOnly = true)
    public OrganizerProfilePageResponse findAll(int page, int size) {
        Pageable pageable = FieldUtils.pageSortedById(page, size);
        return toPageResponse(profileRepository.findAll(pageable));
    }

    @Transactional(readOnly = true)
    public OrganizerProfileResponse findById(Long id) {
        if (id == null || id <= 0) {
            throw new InvalidRequestException("id must be positive");
        }
        return toResponse(findProfileOrThrow(id));
    }

    @Transactional
    public OrganizerProfileResponse replace(Long id, OrganizerProfileReplaceRequest request) {
        if (id == null || id <= 0) {
            throw new InvalidRequestException("id must be positive");
        }
        OrganizerProfile profile = findProfileOrThrow(id);

        String name = FieldUtils.requireText(request.organizationName(), "organizationName", 2, 100);
        String email = FieldUtils.requireEmail(request.email());
        String mission = FieldUtils.requireText(request.mission(), "mission", 5, 1000);
        var causes = FieldUtils.normalizeTags(request.causes(), "causes");

        checkEmailUnique(email, id);

        profile.setOrganizationName(name);
        profile.setEmail(email);
        profile.setMission(mission);
        profile.setCauses(causes);

        return saveAndMap(profile, email);
    }

    @Transactional
    public OrganizerProfileResponse patch(Long id, OrganizerProfilePatchRequest request) {
        if (id == null || id <= 0) {
            throw new InvalidRequestException("id must be positive");
        }
        OrganizerProfile profile = findProfileOrThrow(id);

        if (request.hasOrganizationName()) {
            profile.setOrganizationName(FieldUtils.requireText(request.getOrganizationName(), "organizationName", 2, 100));
        }
        if (request.hasEmail()) {
            String email = FieldUtils.requireEmail(request.getEmail());
            checkEmailUnique(email, id);
            profile.setEmail(email);
        }
        if (request.hasMission()) {
            profile.setMission(FieldUtils.requireText(request.getMission(), "mission", 5, 1000));
        }
        if (request.hasCauses()) {
            profile.setCauses(FieldUtils.normalizeTags(request.getCauses(), "causes"));
        }

        return saveAndMap(profile, profile.getEmail());
    }

    @Transactional(readOnly = true)
    public OrganizerProfilePageResponse searchByTag(String tag, int page, int size) {
        String cleanTag = FieldUtils.normalizeSearchTag(tag);
        Pageable pageable = FieldUtils.pageSortedById(page, size);
        return toPageResponse(profileRepository.findDistinctByTag(cleanTag, pageable));
    }

    private OrganizerProfile findProfileOrThrow(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new OrganizerProfileNotFoundException(id));
    }

    private void checkEmailUnique(String email, Long currentId) {
        profileRepository.findByEmailIgnoreCase(email)
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new DuplicateOrganizerProfileEmailException(email);
                });
    }

    private OrganizerProfileResponse saveAndMap(OrganizerProfile profile, String email) {
        try {
            return toResponse(profileRepository.saveAndFlush(profile));
        } catch (DataIntegrityViolationException ex) {
            if (isUniqueConstraintViolation(ex)) {
                throw new DuplicateOrganizerProfileEmailException(email);
            }
            throw ex;
        }
    }

    private boolean isUniqueConstraintViolation(Throwable throwable) {
        Throwable current = throwable;
        while (current != null) {
            if (current instanceof ConstraintViolationException cve && "23505".equals(cve.getSQLState())) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    private OrganizerProfilePageResponse toPageResponse(Page<OrganizerProfile> pageResult) {
        return new OrganizerProfilePageResponse(
                pageResult.getContent().stream().map(this::toResponse).toList(),
                pageResult.getNumber(),
                pageResult.getSize(),
                pageResult.getTotalElements(),
                pageResult.getTotalPages(),
                pageResult.isFirst(),
                pageResult.isLast()
        );
    }

    private OrganizerProfileResponse toResponse(OrganizerProfile profile) {
        return new OrganizerProfileResponse(
                profile.getId(),
                profile.getOrganizationName(),
                profile.getEmail(),
                profile.getMission(),
                new ArrayList<>(profile.getCauses())
        );
    }
}
