
package ro.iuliab.voluntari.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import ro.iuliab.voluntari.dto.VolunteerProfileRequest;
import ro.iuliab.voluntari.dto.VolunteerProfileResponse;
import ro.iuliab.voluntari.model.User;
import ro.iuliab.voluntari.model.VolunteerProfile;
import ro.iuliab.voluntari.model.enums.UserRole;
import ro.iuliab.voluntari.repository.UserRepository;
import ro.iuliab.voluntari.repository.VolunteerProfileRepository;

@Service
public class VolunteerProfileService {

    private final UserRepository userRepository;
    private final VolunteerProfileRepository volunteerProfileRepository;

    public VolunteerProfileService(
            UserRepository userRepository,
            VolunteerProfileRepository volunteerProfileRepository) {
        this.userRepository = userRepository;
        this.volunteerProfileRepository = volunteerProfileRepository;
    }

    @Transactional
    public VolunteerProfileResponse createProfile(
            String email,
            VolunteerProfileRequest request) {

        User user = getVolunteerUser(email);

        if (volunteerProfileRepository.existsByUserId(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Volunteer profile already exists"
            );
        }

        VolunteerProfile profile = new VolunteerProfile();
        profile.setUser(user);
        profile.setFirstName(request.getFirstName());
        profile.setLastName(request.getLastName());
        profile.setBio(request.getBio());
        profile.setPhone(request.getPhone());
        profile.setCity(request.getCity());
        profile.setEducation(request.getEducation());
        profile.setProfileImageUrl(request.getProfileImageUrl());

        user.setVolunteerProfile(profile);

        VolunteerProfile savedProfile =
                volunteerProfileRepository.save(profile);

        return mapToResponse(savedProfile);
    }

    @Transactional(readOnly = true)
    public VolunteerProfileResponse getMyProfile(String email) {

        User user = getVolunteerUser(email);

        VolunteerProfile profile = volunteerProfileRepository
                .findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Volunteer profile not found"
                ));

        return mapToResponse(profile);
    }

    @Transactional
    public VolunteerProfileResponse updateMyProfile(
            String email,
            VolunteerProfileRequest request) {

        User user = getVolunteerUser(email);

        VolunteerProfile profile = volunteerProfileRepository
                .findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Volunteer profile not found"
                ));

        profile.setFirstName(request.getFirstName());
        profile.setLastName(request.getLastName());
        profile.setBio(request.getBio());
        profile.setPhone(request.getPhone());
        profile.setCity(request.getCity());
        profile.setEducation(request.getEducation());
        profile.setProfileImageUrl(request.getProfileImageUrl());

        return mapToResponse(profile);
    }

    private User getVolunteerUser(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        if (user.getRole() != UserRole.VOLUNTEER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only volunteers can manage volunteer profiles"
            );
        }

        return user;
    }

    private VolunteerProfileResponse mapToResponse(
            VolunteerProfile profile) {

        VolunteerProfileResponse response =
                new VolunteerProfileResponse();

        response.setId(profile.getId());
        response.setEmail(profile.getUser().getEmail());
        response.setFirstName(profile.getFirstName());
        response.setLastName(profile.getLastName());
        response.setBio(profile.getBio());
        response.setPhone(profile.getPhone());
        response.setCity(profile.getCity());
        response.setEducation(profile.getEducation());
        response.setProfileImageUrl(profile.getProfileImageUrl());

        return response;
    }
}
