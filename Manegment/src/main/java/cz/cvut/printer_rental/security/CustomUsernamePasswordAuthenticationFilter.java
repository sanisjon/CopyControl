package cz.cvut.printer_rental.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.ServletException;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;

import java.io.IOException;
import java.util.Map;

public class CustomUsernamePasswordAuthenticationFilter extends UsernamePasswordAuthenticationFilter {

  private final ObjectMapper objectMapper = new ObjectMapper();

  /**
   * Attempts to authenticate the provided credentials from the HTTP request.
   *
   * <p>
   * This method reads the user-provided credentials (username and password) from
   * the request body, creates an authentication token, and delegates the
   * authentication process to the {@link org.springframework.security.authentication.AuthenticationManager}.
   * </p>
   *
   * @param request  the HTTP servlet request, containing the user's authentication details.
   * @param response the HTTP servlet response, used to return additional information if needed.
   * @return an {@link Authentication*/
  @Override
  public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
      throws AuthenticationException {
    try {
      Map<String, String> credentials = objectMapper.readValue(request.getInputStream(), Map.class);
      String username = credentials.get("username");
      String password = credentials.get("password");
      logger.info("attemptAuthentication: " +username + " " + password);
      UsernamePasswordAuthenticationToken authRequest = new UsernamePasswordAuthenticationToken(username, password);
      setDetails(request, authRequest);
      logger.info("UsernamePasswordAuthenticationToken: " +authRequest.toString());
      return this.getAuthenticationManager().authenticate(authRequest);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  /**
   * Handles unsuccessful authentication attempts.
   * <p>
   * Invoked when an authentication attempt fails. This method delegates
   * to the configured {@code AuthenticationFailureHandler} to process the failure response.
   *
   * @param request  the {@link HttpServletRequest} object, representing the client's request
   * @param response the {@link HttpServletResponse} object, representing the response to the client
   * @param failed   the {@link AuthenticationException} containing the details of the*/
  @Override
  protected void unsuccessfulAuthentication(HttpServletRequest request, HttpServletResponse response,
      AuthenticationException failed) throws IOException, ServletException {
    getFailureHandler().onAuthenticationFailure(request, response, failed);
  }

  /**
   * Handles successful authentication events by setting the security context, storing it
   * in the HTTP session, and sending an appropriate response back to the client.
   *
   * @param request the {@link HttpServletRequest} object that contains the request the client has made to the servlet.
   * @param response the {@link HttpServletResponse} object that contains the*/
  @Override
  protected void successfulAuthentication(HttpServletRequest request,
                                          HttpServletResponse response,
                                          FilterChain chain,
                                          Authentication authResult) throws IOException, ServletException {

    logger.info("successfulAuthentication: " + authResult.toString());

    // Vytvoříme nový kontext
    SecurityContext context = SecurityContextHolder.createEmptyContext();
    context.setAuthentication(authResult);
    SecurityContextHolder.setContext(context);

    // uložíme kontext do HTTP session
    request.getSession(true)
            .setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);

    // Můžeš sem dát redirect nebo odpověď – např. 200 OK
    response.setStatus(HttpServletResponse.SC_OK);
    response.getWriter().write("{\"status\": \"success\"}");
    response.getWriter().flush();
  }

}