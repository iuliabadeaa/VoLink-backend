
package ro.iuliab.voluntari.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VolunteerProfileResponse {

    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private String bio;
    private String phone;
    private String city;
    private String education;
    private String profileImageUrl;
}
