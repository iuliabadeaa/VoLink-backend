
package ro.iuliab.voluntari.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import ro.iuliab.voluntari.dto.OrganizationRequest;
import ro.iuliab.voluntari.dto.OrganizationResponse;
import ro.iuliab.voluntari.service.OrganizationService;

import java.util.List;

@RestController
@RequestMapping("/api/organizer/organizations")
public class OrganizationController {

    private final OrganizationService organizationService;

    public OrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrganizationResponse createOrganization(
            Authentication authentication,
            @Valid @RequestBody OrganizationRequest request
    ) {
        return organizationService.createOrganization(
                authentication.getName(),
                request
        );
    }

    @GetMapping
    public List<OrganizationResponse> getMyOrganizations(
            Authentication authentication
    ) {
        return organizationService.getMyOrganizations(
                authentication.getName()
        );
    }

    @GetMapping("/{organizationId}")
    public OrganizationResponse getOrganization(
            Authentication authentication,
            @PathVariable Long organizationId
    ) {
        return organizationService.getOrganization(
                authentication.getName(),
                organizationId
        );
    }

    @PutMapping("/{organizationId}")
    public OrganizationResponse updateOrganization(
            Authentication authentication,
            @PathVariable Long organizationId,
            @Valid @RequestBody OrganizationRequest request
    ) {
        return organizationService.updateOrganization(
                authentication.getName(),
                organizationId,
                request
        );
    }
}
