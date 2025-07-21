package cz.cvut.printer_rental.mailSender.mailSender.security;

import jakarta.servlet.Filter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Value("${security.api-key}")
    private String apiKey;

    /**
     * The {@code apiKeyHeader} variable represents the name of the HTTP header
     * expected to contain the API key for authentication. It is configured
     * through the {@code security.api-key-header} property in the application
     * configuration file.
     *
     * This value is used in conjunction with {@link ApiKeyAuthFilter} to validate
     * incoming API requests by checking the provided API key in the specified
     * header field.
     *
     * Example property configuration:
     * {@code security.api-key-header = X-API-KEY}
     */
    @Value("${security.api-key-header}")
    private String apiKeyHeader;


    /**
     * Configures the {@link SecurityFilterChain} for managing HTTP security settings of the application.
     * This method sets up the security configuration, including disabling CSRF protection, enforcing stateless
     * session management, defining access rules, and adding a custom {@link ApiKeyAuthFilter} to the filter chain.
     *
     * @param http The {@link HttpSecurity} object that allows configuring web-based security for specific HTTP requests.
     * @return The fully configured {@link SecurityFilterChain} instance.
     * @throws Exception If an error occurs during the configuration of the security filter chain.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        ApiKeyAuthFilter apiKeyAuthFilter = new ApiKeyAuthFilter(apiKey, apiKeyHeader);
        http
                .csrf(AbstractHttpConfigurer::disable)  // Disable CSRF for APIs
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // No sessions
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/v1/mail/queue/send").permitAll()  // Explicitly allow POST request
                        .anyRequest().authenticated()  // Require authentication for everything else
                )
                .addFilterBefore(apiKeyAuthFilter, UsernamePasswordAuthenticationFilter.class); // API Key filter

        return http.build();
    }
}
