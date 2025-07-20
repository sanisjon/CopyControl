package cz.cvut.printer_rental.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;

import java.io.IOException;

/**
 * Writes basic login/logout information into the response.
 *
 * Differs from default implementation in that it returns a custom JSON
 * response.
 */
public class AuthenticationSuccess implements AuthenticationSuccessHandler, LogoutSuccessHandler {

  private static final Logger LOG = LoggerFactory.getLogger(AuthenticationSuccess.class);

  private final ObjectMapper mapper;

  public AuthenticationSuccess(ObjectMapper mapper) {
    this.mapper = mapper;
  }

  /**
   * Handles successful authentication events and writes a custom JSON response
   * containing the authentication status, username, and session ID to the HTTP response.
   *
   * @param httpServletRequest the incoming HTTP request, containing session information and context.
   * @param httpServletResponse the HTTP response used to send the custom JSON response back to the client.
   * @param authentication the authentication object containing details about the authenticated user.
   * @throws IOException if an input or output exception occurs while writing the response.
   */
  @Override
  public void onAuthenticationSuccess(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, Authentication authentication) throws IOException {
    final String username = getUsername(authentication);
    final String sessionId = httpServletRequest.getSession().getId();
    if (LOG.isTraceEnabled()) {
      LOG.trace("Successfully authenticated user {}", username);
    }
    final LoginStatus loginStatus = new LoginStatus(true, authentication.isAuthenticated(), username, null, sessionId);
    mapper.writeValue(httpServletResponse.getOutputStream(), loginStatus);
  }

  /**
   * Retrieves the username from the provided authentication object.
   * <p>
   * If the given {@link Authentication} object is {@code null}, an empty string is returned.
   * Otherwise, it extracts the principal from the {@link Authentication} and casts it
   * to {@link UserDetails} to fetch the username.
   *
   * @param authentication the {@link Authentication} object containing the user principal;
   *                        can be {@code null}.
   * @return the username of the authenticated user, or an empty string if the
   *         authentication object is {@code null}.
   */
  private String getUsername(Authentication authentication) {
    if (authentication == null) {
      return "";
    }
    return ((UserDetails) authentication.getPrincipal()).getUsername();
  }

  @Override
  public void onLogoutSuccess(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse,
      Authentication authentication) throws IOException {
    if (LOG.isTraceEnabled()) {
      LOG.trace("Successfully logged out user {}", getUsername(authentication));
    }
    final LoginStatus loginStatus = new LoginStatus(false, true, null, null, null);
    mapper.writeValue(httpServletResponse.getOutputStream(), loginStatus);
  }
}