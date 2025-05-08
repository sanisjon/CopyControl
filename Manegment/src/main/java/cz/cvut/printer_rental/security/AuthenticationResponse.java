package cz.cvut.printer_rental.security;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class AuthenticationResponse {
  private boolean loggedIn;
  private String username;
  private String errorMessage;
  private boolean success;
  private String sessionId;

  public AuthenticationResponse(boolean loggedIn, String username, String errorMessage, boolean success,
      String sessionId) {
    this.loggedIn = loggedIn;
    this.username = username;
    this.errorMessage = errorMessage;
    this.success = success;
    this.sessionId = sessionId;
  }

}