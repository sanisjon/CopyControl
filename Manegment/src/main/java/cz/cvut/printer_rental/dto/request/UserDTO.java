package cz.cvut.printer_rental.dto.request;

import cz.cvut.printer_rental.model.Role;
import cz.cvut.printer_rental.model.User;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserDTO {
    private String username;
    private Role role;
    private String mail;

    public UserDTO(User user) {
        this.mail = user.getEmail();
        this.role = user.getRole();
        this.username = user.getUsername();
    }
}
