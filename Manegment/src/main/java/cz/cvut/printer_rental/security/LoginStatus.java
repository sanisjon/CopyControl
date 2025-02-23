package cz.cvut.printer_rental.security;

public class LoginStatus {
  private boolean loggedIn;
  private boolean authenticated;
  private String username;
  private String errorMessage;
  private String sessionId;

  public LoginStatus(boolean loggedIn, boolean authenticated, String username, String errorMessage, String sessionId) {
    this.loggedIn = loggedIn;
    this.authenticated = authenticated;
    this.username = username;
    this.errorMessage = errorMessage;
    this.sessionId = sessionId;
  }

  public boolean isLoggedIn() {
    return loggedIn;
  }

  public void setLoggedIn(boolean loggedIn) {
    this.loggedIn = loggedIn;
  }

  public boolean isAuthenticated() {
    return authenticated;
  }

  public void setAuthenticated(boolean authenticated) {
    this.authenticated = authenticated;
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

  public String getSessionId() {
    return sessionId;
  }

  public void setSessionId(String sessionId) {
    this.sessionId = sessionId;
  }
}