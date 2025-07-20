package cz.cvut.printer_rental.security;

public class LoginStatus {
  /**
   * Indicates whether the user is currently logged in.
   *
   * This field represents the login state of a user and is utilized
   * in determining and reflecting their authentication status within
   * the system. A value of {@code true} specifies that the user is
   * logged in, while {@code false} signifies that the user is not.
   */
  private boolean loggedIn;
  /**
   * Indicates whether the user has been successfully authenticated.
   * <p>
   * This field represents the authentication status of the current user session.
   * When {@code true}, the user is authenticated; otherwise, {@code false}.
   */
  private boolean authenticated;
  /**
   * Represents the username of a user in the system.
   *
   * <p>This variable is used to store the unique identifier for a user's account.
   * It is typically utilized for authentication, session management, or
   * for displaying personalized information to the user.</p>
   *
   * <p>The value of this variable may be set during the login process or while
   * initializing a user's session, and it can be retrieved whenever the username
   * is needed within the application workflow.</p>
   */
  private String username;
  /**
   * Represents an error message that provides details about an unsuccessful
   * login attempt or authentication failure. This field is used to store
   * user-friendly messages describing the reason for the error, such as
   * invalid credentials or account issues.
   */
  private String errorMessage;
  /**
   * Represents the unique identifier for the current user session.
   * <p>
   * This identifier is typically associated with an active user's session in the system
   * and is used to track and maintain the user's state across requests.
   */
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