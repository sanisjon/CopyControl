package cz.cvut.printer_rental.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.client.RestTemplate;


@Configuration
public class AppConfig {

    /**
     * Creates a bean of PasswordEncoder using BCryptPasswordEncoder.
     * @return a PasswordEncoder instance
     */
    @Bean
    public PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
    @Bean
    public OutputDirectoryConfig outputDirectoryConfig() {
        return new OutputDirectoryConfig();
    }
}
