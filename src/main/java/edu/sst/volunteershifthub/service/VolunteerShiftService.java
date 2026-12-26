package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.VolunteerShiftCreateRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftPageResponse;
import edu.sst.volunteershifthub.dto.VolunteerShiftPatchRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftReplaceRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.entity.VolunteerShift;
import edu.sst.volunteershifthub.exception.InvalidRequestException;
import edu.sst.volunteershifthub.exception.OrganizerProfileNotFoundException;
import edu.sst.volunteershifthub.exception.VolunteerShiftNotFoundException;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;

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
        String title = FieldUtils.requireText(request.title(), "title", 2, 100);
        String description = FieldUtils.requireText(request.description(), "description", 5, 1000);
        var tags = FieldUtils.normalizeTags(request.causeTags(), "causeTags");
        OrganizerProfile owner = findOwnerOrThrow(request.organizerId());

        VolunteerShift shift = new VolunteerShift(title, description, tags, owner);
        return toResponse(shiftRepository.save(shift));
    }

    @Transactional(readOnly = true)
    public VolunteerShiftPageResponse findAll(int page, int size) {
        Pageable pageable = FieldUtils.pageSortedById(page, size);
        return toPageResponse(shiftRepository.findAll(pageable));
    }

    @Transactional(readOnly = true)
    public VolunteerShiftResponse findById(Long id) {
        if (id == null || id <= 0) {
            throw new InvalidRequestException("id must be positive");
        }
        return toResponse(findShiftOrThrow(id));
    }

    @Transactional
    public VolunteerShiftResponse replace(Long id, VolunteerShiftReplaceRequest request) {
        if (id == null || id <= 0) {
            throw new InvalidRequestException("id must be positive");
        }
        VolunteerShift shift = findShiftOrThrow(id);

        String title = FieldUtils.requireText(request.title(), "title", 2, 100);
        String description = FieldUtils.requireText(request.description(), "description", 5, 1000);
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
        if (id == null || id <= 0) {
            throw new InvalidRequestException("id must be positive");
        }
        VolunteerShift shift = findShiftOrThrow(id);

        if (request.hasTitle()) {
            shift.setTitle(FieldUtils.requireText(request.getTitle(), "title", 2, 100));
        }
        if (request.hasDescription()) {
            shift.setDescription(FieldUtils.requireText(request.getDescription(), "description", 5, 1000));
        }
        if (request.hasCauseTags()) {
            shift.setCauseTags(FieldUtils.normalizeTags(request.getCauseTags(), "causeTags"));
        }
        if (request.hasOrganizerId()) {
            shift.setOwner(findOwnerOrThrow(request.getOrganizerId()));
        }

        return toResponse(shiftRepository.save(shift));
    }

    @Transactional(readOnly = true)
    public VolunteerShiftPageResponse searchByTag(String tag, int page, int size) {
        String cleanTag = FieldUtils.normalizeSearchTag(tag);
        Pageable pageable = FieldUtils.pageSortedById(page, size);
        return toPageResponse(shiftRepository.findDistinctByTag(cleanTag, pageable));
    }

    @Transactional(readOnly = true)
    public VolunteerShiftPageResponse findByOwnerId(Long ownerId, int page, int size) {
        if (ownerId == null || ownerId <= 0) {
            throw new InvalidRequestException("ownerId must be positive");
        }
        Pageable pageable = FieldUtils.pageSortedById(page, size);
        if (!profileRepository.existsById(ownerId)) {
            throw new OrganizerProfileNotFoundException(ownerId);
        }
        return toPageResponse(shiftRepository.findByOwner_Id(ownerId, pageable));
    }

    private VolunteerShift findShiftOrThrow(Long id) {
        return shiftRepository.findById(id)
                .orElseThrow(() -> new VolunteerShiftNotFoundException(id));
    }

    private OrganizerProfile findOwnerOrThrow(Long organizerId) {
        if (organizerId == null || organizerId <= 0) {
            throw new InvalidRequestException("organizerId must be positive");
        }
        return profileRepository.findById(organizerId)
                .orElseThrow(() -> new OrganizerProfileNotFoundException(organizerId));
    }

    private VolunteerShiftPageResponse toPageResponse(Page<VolunteerShift> pageResult) {
        return new VolunteerShiftPageResponse(
                pageResult.getContent().stream().map(this::toResponse).toList(),
                pageResult.getNumber(),
                pageResult.getSize(),
                pageResult.getTotalElements(),
                pageResult.getTotalPages(),
                pageResult.isFirst(),
                pageResult.isLast()
        );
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
