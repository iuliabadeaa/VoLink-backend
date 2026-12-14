
package ro.iuliab.voluntari.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class RoleTestController {

    @GetMapping("/volunteer/test")
    public String volunteerTest() {
        return "Access granted: VOLUNTEER";
    }

    @GetMapping("/organizer/test")
    public String organizerTest() {
        return "Access granted: ORGANIZER";
    }

    @GetMapping("/admin/test")
    public String adminTest() {
        return "Access granted: ADMIN";
    }
}
