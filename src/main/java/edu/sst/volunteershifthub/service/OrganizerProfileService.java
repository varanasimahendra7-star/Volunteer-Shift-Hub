package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.OrganizerProfileCreateRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfilePatchRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileReplaceRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class OrganizerProfileService {

    private final OrganizerProfileRepository profileRepository;

    public OrganizerProfileService(OrganizerProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Transactional
    public OrganizerProfileResponse create(OrganizerProfileCreateRequest request) {
        String name = FieldUtils.requireText(request.organizationName(), "organizationName");
        String email = FieldUtils.requireText(request.email(), "email");
        String mission = FieldUtils.requireText(request.mission(), "mission");
        var causes = FieldUtils.normalizeTags(request.causes(), "causes");

        checkEmailUnique(email, null);

        OrganizerProfile profile = new OrganizerProfile(name, email, mission, causes);
        return toResponse(profileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<OrganizerProfileResponse> findAll() {
        return profileRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrganizerProfileResponse findById(Long id) {
        return toResponse(findProfileOrThrow(id));
    }

    @Transactional
    public OrganizerProfileResponse replace(Long id, OrganizerProfileReplaceRequest request) {
        OrganizerProfile profile = findProfileOrThrow(id);

        String name = FieldUtils.requireText(request.organizationName(), "organizationName");
        String email = FieldUtils.requireText(request.email(), "email");
        String mission = FieldUtils.requireText(request.mission(), "mission");
        var causes = FieldUtils.normalizeTags(request.causes(), "causes");

        checkEmailUnique(email, id);

        profile.setOrganizationName(name);
        profile.setEmail(email);
        profile.setMission(mission);
        profile.setCauses(causes);

        return toResponse(profileRepository.save(profile));
    }

    @Transactional
    public OrganizerProfileResponse patch(Long id, OrganizerProfilePatchRequest request) {
        OrganizerProfile profile = findProfileOrThrow(id);

        // Omitted or explicit null fields keep their existing values; non-null values are validated
        if (request.organizationName() != null) {
            profile.setOrganizationName(FieldUtils.requireText(request.organizationName(), "organizationName"));
        }
        if (request.email() != null) {
            String email = FieldUtils.requireText(request.email(), "email");
            checkEmailUnique(email, id);
            profile.setEmail(email);
        }
        if (request.mission() != null) {
            profile.setMission(FieldUtils.requireText(request.mission(), "mission"));
        }
        if (request.causes() != null) {
            profile.setCauses(FieldUtils.normalizeTags(request.causes(), "causes"));
        }

        return toResponse(profileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<OrganizerProfileResponse> searchByTag(String tag) {
        String cleanTag = FieldUtils.requireText(tag, "tag");
        return profileRepository.findDistinctByTag(cleanTag).stream()
                .map(this::toResponse)
                .toList();
    }

    private OrganizerProfile findProfileOrThrow(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Organizer profile not found: " + id
                ));
    }

    private void checkEmailUnique(String email, Long currentId) {
        profileRepository.findByEmailIgnoreCase(email)
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Contact email already exists: " + email
                    );
                });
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
