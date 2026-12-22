package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.VolunteerShiftCreateRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftPatchRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftReplaceRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.entity.VolunteerShift;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class VolunteerShiftService {

    private final VolunteerShiftRepository shiftRepository;
    private final OrganizerProfileRepository profileRepository;

    public VolunteerShiftService(
            VolunteerShiftRepository shiftRepository,
            OrganizerProfileRepository profileRepository
    ) {
        this.shiftRepository = shiftRepository;
        this.profileRepository = profileRepository;
    }

    @Transactional
    public VolunteerShiftResponse create(VolunteerShiftCreateRequest request) {
        String title = FieldUtils.requireText(request.title(), "title");
        String description = FieldUtils.requireText(request.description(), "description");
        var tags = FieldUtils.normalizeTags(request.causeTags(), "causeTags");
        OrganizerProfile owner = findOwnerOrThrow(request.organizerId());

        VolunteerShift shift = new VolunteerShift(title, description, tags, owner);
        return toResponse(shiftRepository.save(shift));
    }

    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> findAll() {
        return shiftRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public VolunteerShiftResponse findById(Long id) {
        return toResponse(findShiftOrThrow(id));
    }

    @Transactional
    public VolunteerShiftResponse replace(Long id, VolunteerShiftReplaceRequest request) {
        VolunteerShift shift = findShiftOrThrow(id);

        String title = FieldUtils.requireText(request.title(), "title");
        String description = FieldUtils.requireText(request.description(), "description");
        var tags = FieldUtils.normalizeTags(request.causeTags(), "causeTags");
        OrganizerProfile owner = findOwnerOrThrow(request.organizerId());

        shift.setTitle(title);
        shift.setDescription(description);
        shift.setCauseTags(tags);
        shift.setOwner(owner);

        return toResponse(shiftRepository.save(shift));
    }

    @Transactional
    public VolunteerShiftResponse patch(Long id, VolunteerShiftPatchRequest request) {
        VolunteerShift shift = findShiftOrThrow(id);

        // Omitted or explicit null fields keep their existing values; non-null values are validated
        if (request.title() != null) {
            shift.setTitle(FieldUtils.requireText(request.title(), "title"));
        }
        if (request.description() != null) {
            shift.setDescription(FieldUtils.requireText(request.description(), "description"));
        }
        if (request.causeTags() != null) {
            shift.setCauseTags(FieldUtils.normalizeTags(request.causeTags(), "causeTags"));
        }
        if (request.organizerId() != null) {
            shift.setOwner(findOwnerOrThrow(request.organizerId()));
        }

        return toResponse(shiftRepository.save(shift));
    }

    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> searchByTag(String tag) {
        String cleanTag = FieldUtils.requireText(tag, "tag");
        return shiftRepository.findDistinctByTag(cleanTag).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> findByOwnerId(Long ownerId) {
        if (!profileRepository.existsById(ownerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Organizer profile not found: " + ownerId
            );
        }
        return shiftRepository.findByOwner_Id(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private VolunteerShift findShiftOrThrow(Long id) {
        return shiftRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Volunteer shift not found: " + id
                ));
    }

    private OrganizerProfile findOwnerOrThrow(Long organizerId) {
        if (organizerId == null || organizerId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "organizerId must be positive");
        }
        return profileRepository.findById(organizerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Organizer profile not found: " + organizerId
                ));
    }

    private VolunteerShiftResponse toResponse(VolunteerShift shift) {
        return new VolunteerShiftResponse(
                shift.getId(),
                shift.getTitle(),
                shift.getDescription(),
                new ArrayList<>(shift.getCauseTags()),
                shift.getOwner().getId()
        );
    }
}
