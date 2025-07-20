package cz.cvut.printer_rental.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.client.RestTemplate;


@Configuration
public class AppConfig {

    /**
     * Provides a bean of type {@link PasswordEncoder} configured with {@link BCryptPasswordEncoder}.
     * This bean is used for encoding passwords securely within the application.
     *
     * @return an instance of {@link PasswordEncoder} that uses BCrypt hashing algorithm
     */
    @Bean
    public PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}

    /**
     * Creates and provides a {@link RestTemplate} bean for making RESTful HTTP requests.
     *
     * @return a new instance of {@link RestTemplate} for use in consuming REST APIs
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
    /**
     * Provides the configuration for the output directory used by the application.
     * <p>
     * The {@link OutputDirectoryConfig} determines the directory where application outputs
     * will be stored. It resolves the directory using the following priority:
     * <ol>
     *     <li>Environment variable <code>OUTPUT_DIR</code></li>
     *     <li>System property <code>output.dir</code></li>
     *     <li>Defaults to a folder named <code>InvoiceOutput</code> in the user's
     *     current working directory</li>
     * </ol>
     * If the resolved directory does not exist, it will attempt to create it.
     *
     * @return a new instance of {@link OutputDirectoryConfig} containing the resolved output directory configuration
     * @throws RuntimeException if the output directory cannot be created
     */
    @Bean
    public OutputDirectoryConfig outputDirectoryConfig() {
        return new OutputDirectoryConfig();
    }
}
