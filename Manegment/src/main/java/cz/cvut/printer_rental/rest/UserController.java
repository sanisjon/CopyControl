package cz.cvut.printer_rental.rest;

import cz.cvut.printer_rental.dto.request.UserDTO;
import cz.cvut.printer_rental.service.UserService;
import cz.cvut.printer_rental.model.User;
import cz.cvut.printer_rental.security.SecurityUtils;
import cz.cvut.printer_rental.security.UserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

@RestController
@RequestMapping("/api/v1/user")
// @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_MECHANIC')")
public class UserController {

  private final UserService userService;

  @Autowired
  public UserController(UserService userService) {
    this.userService = userService;
  }

  /**
   * Retrieves the details of the currently authenticated user.
   * The method fetches the authenticated user's information and maps it
   * into a {@link UserDTO} object. If the current user cannot be found or
   * an error occurs, it returns a 404 HTTP response.
   *
   * @return a {@link ResponseEntity} containing:
   *         - a {@link UserDTO} object with the current user's details on success
   *         - a 404 HTTP response if the user is not found or an error occurs
   */
  @GetMapping("/details")
  public ResponseEntity<UserDTO> getCurrentUsername() {
    try {
      User user = Objects.requireNonNull(userService.getCurentUser());
      UserDTO dto = new UserDTO(user);
      return ResponseEntity.ok(dto);
    }catch (Exception e) {
      System.out.println(e.getMessage());
      return ResponseEntity.notFound().build();
    }
  }
}
