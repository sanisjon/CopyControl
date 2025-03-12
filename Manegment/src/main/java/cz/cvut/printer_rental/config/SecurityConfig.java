package cz.cvut.printer_rental.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import cz.cvut.printer_rental.security.AuthenticationFailure;
import cz.cvut.printer_rental.security.AuthenticationSuccess;
import cz.cvut.printer_rental.security.CustomUsernamePasswordAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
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
@EnableMethodSecurity // Allow methods to be secured using annotation @PreAuthorize and @PostAuthorize
@Profile("!test")
public class SecurityConfig {

  private final ObjectMapper objectMapper;
  private final AuthenticationConfiguration authenticationConfiguration;

  public SecurityConfig(ObjectMapper objectMapper, AuthenticationConfiguration authenticationConfiguration) {
    this.objectMapper = objectMapper;
    this.authenticationConfiguration = authenticationConfiguration;
  }

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    final AuthenticationSuccess authSuccess = authenticationSuccess();
    final AuthenticationFailure authFailure = authenticationFailureHandler();

    http.authorizeHttpRequests((auth) -> auth.anyRequest().permitAll())
        .exceptionHandling(ehc -> ehc.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
        .csrf(AbstractHttpConfigurer::disable)
        .cors(conf -> conf.configurationSource(corsConfigurationSource()))
        .headers(customizer -> customizer.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))
        .addFilterAt(customUsernamePasswordAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class)
        .logout(lgt -> lgt.logoutRequestMatcher(new AntPathRequestMatcher("/auth/logout", "POST"))
            .logoutSuccessHandler(authSuccess)
            .invalidateHttpSession(true)
            .deleteCookies("JSESSIONID"));

    return http.build();
  }

  private CustomUsernamePasswordAuthenticationFilter customUsernamePasswordAuthenticationFilter() throws Exception {
    CustomUsernamePasswordAuthenticationFilter filter = new CustomUsernamePasswordAuthenticationFilter();
    filter.setAuthenticationManager(authenticationManager());
    filter.setAuthenticationSuccessHandler(authenticationSuccess());
    filter.setAuthenticationFailureHandler(authenticationFailureHandler());
    filter.setRequiresAuthenticationRequestMatcher(new AntPathRequestMatcher("/auth/login", "POST"));
    return filter;
  }

  @Bean
  public AuthenticationManager authenticationManager() throws Exception {
    return authenticationConfiguration.getAuthenticationManager();
  }

  private AuthenticationFailure authenticationFailureHandler() {
    return new AuthenticationFailure(objectMapper);
  }

  private AuthenticationSuccess authenticationSuccess() {
    return new AuthenticationSuccess(objectMapper);
  }

  private CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowCredentials(true);
    configuration.setAllowedOrigins(List.of("http://localhost:3000"));
    configuration.setAllowedMethods(List.of("*"));
    configuration.addExposedHeader(HttpHeaders.LOCATION);
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
  }
}
