
package ro.iuliab.voluntari.dto;

import ro.iuliab.voluntari.model.enums.UserRole;

public class LoginResponse {

    private Long id;
    private String email;
    private UserRole role;
    private String token;

    public LoginResponse(
            Long id,
            String email,
            UserRole role,
            String token) {

        this.id = id;
        this.email = email;
        this.role = role;
        this.token = token;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public UserRole getRole() {
        return role;
    }

    public String getToken() {
        return token;
    }
}
