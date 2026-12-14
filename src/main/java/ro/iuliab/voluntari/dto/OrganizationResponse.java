
package ro.iuliab.voluntari.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
public class OrganizationResponse {

    private Long id;
    private String name;
    private String description;
    private String logoUrl;
    private String website;
    private String email;
    private String phone;
    private String address;
    private String city;
    private boolean verified;
    private OffsetDateTime createdAt;
    private String organizationRole;
}
