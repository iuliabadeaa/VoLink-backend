
package ro.iuliab.voluntari.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import ro.iuliab.voluntari.dto.OrganizationRequest;
import ro.iuliab.voluntari.dto.OrganizationResponse;
import ro.iuliab.voluntari.model.Organization;
import ro.iuliab.voluntari.model.OrganizationMember;
import ro.iuliab.voluntari.model.User;
import ro.iuliab.voluntari.model.enums.OrganizationRole;
import ro.iuliab.voluntari.model.enums.UserRole;
import ro.iuliab.voluntari.repository.OrganizationMemberRepository;
import ro.iuliab.voluntari.repository.OrganizationRepository;
import ro.iuliab.voluntari.repository.UserRepository;

import java.util.List;

@Service
public class OrganizationService {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository organizationMemberRepository;

    public OrganizationService(
            UserRepository userRepository,
            OrganizationRepository organizationRepository,
            OrganizationMemberRepository organizationMemberRepository
    ) {
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.organizationMemberRepository = organizationMemberRepository;
    }

    @Transactional
    public OrganizationResponse createOrganization(
            String email,
            OrganizationRequest request
    ) {
        User user = getOrganizer(email);

        Organization organization = new Organization();
        updateOrganizationFields(organization, request);

        organization = organizationRepository.save(organization);

        OrganizationMember member = new OrganizationMember();
        member.setOrganization(organization);
        member.setUser(user);
        member.setOrganizationRole(OrganizationRole.OWNER);

        organizationMemberRepository.save(member);

        return mapToResponse(organization, member);
    }

    @Transactional(readOnly = true)
    public List<OrganizationResponse> getMyOrganizations(String email) {
        User user = getOrganizer(email);

        List<OrganizationMember> memberships =
                organizationMemberRepository.findByUserId(user.getId());

        return memberships.stream()
                .map(member -> mapToResponse(
                        member.getOrganization(),
                        member
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public OrganizationResponse getOrganization(
            String email,
            Long organizationId
    ) {
        User user = getOrganizer(email);
        OrganizationMember member = getMembership(
                organizationId,
                user.getId()
        );

        return mapToResponse(member.getOrganization(), member);
    }

    @Transactional
    public OrganizationResponse updateOrganization(
            String email,
            Long organizationId,
            OrganizationRequest request
    ) {
        User user = getOrganizer(email);

        OrganizationMember member = getMembership(
                organizationId,
                user.getId()
        );

        if (member.getOrganizationRole() != OrganizationRole.OWNER
                && member.getOrganizationRole() != OrganizationRole.MANAGER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You do not have permission to update this organization"
            );
        }

        Organization organization = member.getOrganization();
        updateOrganizationFields(organization, request);

        organizationRepository.save(organization);

        return mapToResponse(organization, member);
    }

    private User getOrganizer(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        if (user.getRole() != UserRole.ORGANIZER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only organizers can manage organizations"
            );
        }

        return user;
    }

    private OrganizationMember getMembership(
            Long organizationId,
            Long userId
    ) {
        return organizationMemberRepository
                .findByOrganizationIdAndUserId(organizationId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Organization not found or you are not a member"
                ));
    }

    private void updateOrganizationFields(
            Organization organization,
            OrganizationRequest request
    ) {
        organization.setName(request.getName());
        organization.setDescription(request.getDescription());
        organization.setLogoUrl(request.getLogoUrl());
        organization.setWebsite(request.getWebsite());
        organization.setEmail(request.getEmail());
        organization.setPhone(request.getPhone());
        organization.setAddress(request.getAddress());
        organization.setCity(request.getCity());
    }

    private OrganizationResponse mapToResponse(
            Organization organization,
            OrganizationMember member
    ) {
        OrganizationResponse response = new OrganizationResponse();

        response.setId(organization.getId());
        response.setName(organization.getName());
        response.setDescription(organization.getDescription());
        response.setLogoUrl(organization.getLogoUrl());
        response.setWebsite(organization.getWebsite());
        response.setEmail(organization.getEmail());
        response.setPhone(organization.getPhone());
        response.setAddress(organization.getAddress());
        response.setCity(organization.getCity());
        response.setVerified(organization.isVerified());
        response.setCreatedAt(organization.getCreatedAt());
        response.setOrganizationRole(
                member.getOrganizationRole().name()
        );

        return response;
    }
}
