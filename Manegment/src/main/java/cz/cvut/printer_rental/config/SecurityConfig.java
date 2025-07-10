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

  @Autowired
  public SecurityConfig(ObjectMapper objectMapper, AuthenticationConfiguration authenticationConfiguration) {
    this.objectMapper = objectMapper;
    this.authenticationConfiguration = authenticationConfiguration;
  }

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

  private CustomUsernamePasswordAuthenticationFilter customUsernamePasswordAuthenticationFilter() throws Exception {
    CustomUsernamePasswordAuthenticationFilter filter = new CustomUsernamePasswordAuthenticationFilter();
    filter.setAuthenticationManager(authenticationManager());
    filter.setAuthenticationSuccessHandler(authenticationSuccess());
    filter.setAuthenticationFailureHandler(authenticationFailureHandler());
    filter.setRequiresAuthenticationRequestMatcher(new AntPathRequestMatcher("/login", "POST"));
    return filter;
  }

  @Bean
  public AuthenticationManager authenticationManager() throws Exception {return authenticationConfiguration.getAuthenticationManager();}

  private AuthenticationFailure authenticationFailureHandler() {
    return new AuthenticationFailure(objectMapper);
  }

  private AuthenticationSuccess authenticationSuccess() {
    return new AuthenticationSuccess(objectMapper);
  }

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
