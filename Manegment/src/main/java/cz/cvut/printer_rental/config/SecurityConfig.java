package cz.cvut.printer_rental.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import cz.cvut.printer_rental.security.AuthenticationFailure;
import cz.cvut.printer_rental.security.AuthenticationSuccess;
import cz.cvut.printer_rental.security.CustomUsernamePasswordAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

import java.util.List;
@Configuration
@EnableWebSecurity // Allows Spring Security
@EnableMethodSecurity(prePostEnabled = true) // Allow methods to be secured using annotation @PreAuthorize and @PostAuthorize
@Profile("!test")
public class SecurityConfig {

  private final ObjectMapper objectMapper;
  private final AuthenticationConfiguration authenticationConfiguration;

  /**
   * Constructs a new instance of {@code SecurityConfig} with the specified dependencies.
   * <p>
   * This constructor initializes the configuration by injecting required beans
   * specific to security and authentication setup.
   *
   * @param objectMapper the {@link ObjectMapper} instance for handling JSON processing
   * @param authenticationConfiguration the {@link AuthenticationConfiguration} instance for managing authentication settings
   */
  @Autowired
  public SecurityConfig(ObjectMapper objectMapper, AuthenticationConfiguration authenticationConfiguration) {
    this.objectMapper = objectMapper;
    this.authenticationConfiguration = authenticationConfiguration;
  }

  /**
   * Configures the security filter chain for the application, specifying how HTTP security is handled.
   * <p>
   * This method sets up the following:
   * <ul>
   *     <li>Disables CSRF protection.</li>
   *     <li>Enables CORS with default configuration.</li>
   *     <li>Configures exception handling to return "401 Unauthorized" for unauthorized requests.</li>
   *     <li>Adjusts headers to set the `frame-options` policy to "same-origin".</li>
   *     <li>Adds a custom username-password authentication filter.</li>
   *     <li>Defines access rules for specific endpoints:</li>
   *     <ul>
   *         <li>Permits access to the "/login" endpoint.</li>
   *         <li>Restricts access to "/api/v1/user/details" to authenticated users.</li>
   *         <li>Permits access to "/api/v1/printers/data" and "/api/v1/report/**".</li>
   *         <li>Enforces authentication for all other endpoints.</li>
   *     </ul>
   *     <li>Configures logout functionality, including session invalidation and cookie deletion.</li>
   * </ul>
   *
   * @param http an instance of {@link HttpSecurity} used to configure web-based security for specific HTTP requests
   * @return the configured {@link SecurityFilterChain} for the application
   * @throws Exception if any configuration error occurs
   */
  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
        .csrf(AbstractHttpConfigurer::disable)
        .cors(Customizer.withDefaults()) // použije CORS bean níže
        .exceptionHandling(ehc -> ehc.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
        .headers(customizer -> customizer.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))
        .addFilterAt(customUsernamePasswordAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class)
//        .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers("/login").permitAll()              // login volně přístupný
                    .requestMatchers("api/v1/user/details").authenticated()    // /details vyžaduje přihlášení
                    .requestMatchers("/api/v1/printers/data").permitAll()   // povoleno pro agenty
                    .requestMatchers("/api/v1/report/**").permitAll()
                    .anyRequest().authenticated())                      // ostatní také
            .logout(lgt -> lgt
            .logoutRequestMatcher(new AntPathRequestMatcher("/logout", "POST"))
            .logoutSuccessHandler(authenticationSuccess())
            .invalidateHttpSession(true)
            .deleteCookies("JSESSIONID")
        );
    return http.build();
  }

  /**
   * Creates and configures an instance of {@link CustomUsernamePasswordAuthenticationFilter}.
   *
   * <p>This method initializes a {@link CustomUsernamePasswordAuthenticationFilter} with the following configurations:
   * <ul>
   *   <li>Sets the {@link AuthenticationManager} for managing authentication requests.</li>
   *   <li>Configures the {@link AuthenticationSuccessHandler} to handle successful authentication attempts.</li>
   *   <li>Configures the {@link AuthenticationFailureHandler} to handle failed authentication attempts.</li>
   *   <li>Defines the request matcher to intercept authentication requests at the "/login" endpoint via POST method.</li>
   * </ul>
   *
   * @return a fully configured instance of {@link CustomUsernamePasswordAuthenticationFilter}
   * @throws Exception if an error occurs during filter initialization
   */
  private CustomUsernamePasswordAuthenticationFilter customUsernamePasswordAuthenticationFilter() throws Exception {
    CustomUsernamePasswordAuthenticationFilter filter = new CustomUsernamePasswordAuthenticationFilter();
    filter.setAuthenticationManager(authenticationManager());
    filter.setAuthenticationSuccessHandler(authenticationSuccess());
    filter.setAuthenticationFailureHandler(authenticationFailureHandler());
    filter.setRequiresAuthenticationRequestMatcher(new AntPathRequestMatcher("/login", "POST"));
    return filter;
  }

  /**
   * Provides an instance of {@link AuthenticationManager} based on the application's
   * {@link AuthenticationConfiguration}.
   * <p>
   * This bean is used to manage authentication processes within the Spring Security
   * context, configured automatically based on the application's security settings.
   *
   * @return an instance of {@link AuthenticationManager} for handling authentication requests
   * @throws Exception if any issue occurs during the creation of the {@link AuthenticationManager}
   */
  @Bean
  public AuthenticationManager authenticationManager() throws Exception {return authenticationConfiguration.getAuthenticationManager();}

  /**
   * Creates and returns an instance of {@link AuthenticationFailure}.
   * <p>
   * This method constructs the {@link AuthenticationFailure} using the provided {@link ObjectMapper},
   * allowing it to handle authentication failure events in the application.
   *
   * @return an instance of {@link AuthenticationFailure} configured to handle authentication failure responses
   */
  private AuthenticationFailure authenticationFailureHandler() {
    return new AuthenticationFailure(objectMapper);
  }

  /**
   * Creates and returns an instance of {@link AuthenticationSuccess}.
   * <p>
   * The {@link AuthenticationSuccess} object is configured with an {@link ObjectMapper}
   * to handle JSON serialization for writing authentication success responses.
   *
   * @return an instance of {@link AuthenticationSuccess} configured with the application's {@link ObjectMapper}
   */
  private AuthenticationSuccess authenticationSuccess() {
    return new AuthenticationSuccess(objectMapper);
  }

  /**
   * Configures and provides a {@link CorsConfigurationSource} bean for handling CORS (Cross-Origin Resource Sharing) settings.
   * <p>
   * This method sets up the CORS configuration to permit requests from specific origins, with specified HTTP methods,
   * and allows all headers to simplify client-server interactions. It also enables credentials sharing
   * and configures a preflight request cache duration.
   *
   * @return an instance of {@link CorsConfigurationSource} with the defined CORS configuration
   */
  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOrigins(List.of("http://localhost:3000")); // Vite dev server
    config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    config.setAllowedHeaders(List.of("*")); // klidně upřesnit později
    config.setAllowCredentials(true);
    config.setMaxAge(3600L); // optimalizace pro preflight cache

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config);
    return source;
  }
}
