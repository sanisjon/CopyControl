package cz.cvut.printer_rental.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class AuthenticationFailure implements AuthenticationFailureHandler {

  private final ObjectMapper objectMapper;

  public AuthenticationFailure(ObjectMapper objectMapper) {
    this.objectMapper = objectMapper;
  }

  /**
   * Handles authentication failure events by responding with an HTTP 401 (Unauthorized) status
   * and a JSON payload containing failure details.
   *
   * @param request   the {@link HttpServletRequest} that triggered the authentication attempt.
   * @param response  the {@link HttpServletResponse} for sending the failure response.
   * @param exception the {@link AuthenticationException} that encapsulates the authentication failure details.
   * @throws IOException if an input or output error occurs while writing the response.
   */
  @Override
  public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
      AuthenticationException exception) throws IOException {
    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    response.setContentType("application/json");
    response.getWriter().write(
        objectMapper.writeValueAsString(new AuthenticationResponse(false, null, exception.getMessage(), false, null)));
  }
}