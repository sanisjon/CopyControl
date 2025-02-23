package cz.cvut.printer_rental.security;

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

  public boolean isLoggedIn() {
    return loggedIn;
  }

  public void setLoggedIn(boolean loggedIn) {
    this.loggedIn = loggedIn;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getErrorMessage() {
    return errorMessage;
  }

  public void setErrorMessage(String errorMessage) {
    this.errorMessage = errorMessage;
  }

  public boolean isSuccess() {
    return success;
  }

  public void setSuccess(boolean success) {
    this.success = success;
  }

  public String getSessionId() {
    return sessionId;
  }

  public void setSessionId(String sessionId) {
    this.sessionId = sessionId;
  }
}