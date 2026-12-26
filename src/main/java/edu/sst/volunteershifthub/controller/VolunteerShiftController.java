package edu.sst.volunteershifthub.controller;

import edu.sst.volunteershifthub.dto.VolunteerShiftCreateRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftPageResponse;
import edu.sst.volunteershifthub.dto.VolunteerShiftPatchRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftReplaceRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.service.VolunteerShiftService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/api/listings")
public class VolunteerShiftController {

    private final VolunteerShiftService shiftService;

    public VolunteerShiftController(VolunteerShiftService shiftService) {
        this.shiftService = shiftService;
    }

    @PostMapping
    public ResponseEntity<VolunteerShiftResponse> create(@Valid @RequestBody VolunteerShiftCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(shiftService.create(request));
    }

    @GetMapping
    public ResponseEntity<VolunteerShiftPageResponse> findAll(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page must be at least 0") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "Size must be at least 1") @Max(value = 100, message = "Size must be at most 100") int size
    ) {
        return ResponseEntity.ok(shiftService.findAll(page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VolunteerShiftResponse> findById(
            @PathVariable @Positive(message = "Shift ID must be positive") Long id
    ) {
        return ResponseEntity.ok(shiftService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VolunteerShiftResponse> replace(
            @PathVariable @Positive(message = "Shift ID must be positive") Long id,
            @Valid @RequestBody VolunteerShiftReplaceRequest request
    ) {
        return ResponseEntity.ok(shiftService.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<VolunteerShiftResponse> patch(
            @PathVariable @Positive(message = "Shift ID must be positive") Long id,
            @Valid @RequestBody VolunteerShiftPatchRequest request
    ) {
        return ResponseEntity.ok(shiftService.patch(id, request));
    }

    @GetMapping("/search")
    public ResponseEntity<VolunteerShiftPageResponse> searchByTag(
            @RequestParam @NotBlank(message = "Tag is required") @Size(min = 1, max = 40, message = "Tag must be between 1 and 40 characters") String tag,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page must be at least 0") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "Size must be at least 1") @Max(value = 100, message = "Size must be at most 100") int size
    ) {
        return ResponseEntity.ok(shiftService.searchByTag(tag, page, size));
    }

    @GetMapping("/by-owner/{ownerId}")
    public ResponseEntity<VolunteerShiftPageResponse> findByOwnerId(
            @PathVariable @Positive(message = "Owner ID must be positive") Long ownerId,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page must be at least 0") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "Size must be at least 1") @Max(value = 100, message = "Size must be at most 100") int size
    ) {
        return ResponseEntity.ok(shiftService.findByOwnerId(ownerId, page, size));
    }
}
