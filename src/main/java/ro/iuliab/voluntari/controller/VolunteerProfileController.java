
package ro.iuliab.voluntari.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import ro.iuliab.voluntari.dto.VolunteerProfileRequest;
import ro.iuliab.voluntari.dto.VolunteerProfileResponse;
import ro.iuliab.voluntari.service.VolunteerProfileService;

@RestController
@RequestMapping("/api/volunteer/profile")
public class VolunteerProfileController {

    private final VolunteerProfileService volunteerProfileService;

    public VolunteerProfileController(
            VolunteerProfileService volunteerProfileService) {
        this.volunteerProfileService = volunteerProfileService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VolunteerProfileResponse createProfile(
            Authentication authentication,
            @Valid @RequestBody VolunteerProfileRequest request) {

        return volunteerProfileService.createProfile(
                authentication.getName(),
                request
        );
    }

    @GetMapping
    public VolunteerProfileResponse getMyProfile(
            Authentication authentication) {

        return volunteerProfileService.getMyProfile(
                authentication.getName()
        );
    }

    @PutMapping
    public VolunteerProfileResponse updateMyProfile(
            Authentication authentication,
            @Valid @RequestBody VolunteerProfileRequest request) {

        return volunteerProfileService.updateMyProfile(
                authentication.getName(),
                request
        );
    }
}