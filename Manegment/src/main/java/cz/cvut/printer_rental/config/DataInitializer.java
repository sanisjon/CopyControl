package cz.cvut.printer_rental.config;

import cz.cvut.printer_rental.dao.UserDao;
import cz.cvut.printer_rental.service.UserService;
import cz.cvut.printer_rental.model.PhoneNumber;
import cz.cvut.printer_rental.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
/**
 * Initializes default user accounts on application startup.
 * <p>
 * This class implements {@link CommandLineRunner} and is executed after the Spring application context is loaded.
 * It checks if predefined users (admin and mechanic) exist in the system,
 * and if not, creates and saves them using {@link UserService}.
 * Users created:
 * <ul>
 *   <li><strong>admin</strong> – with role <code>ROLE_ADMIN</code></li>
 *   <li><strong>mechanic</strong> – with role <code>ROLE_MECHANIC</code></li>
 * </ul>
 *
 * Passwords are encoded using the provided {@link PasswordEncoder}.
 *
 */
@Slf4j
@Order(1)
@Component
public class DataInitializer implements CommandLineRunner {

  private final PasswordEncoder passwordEncoder;
  private final UserService userService;

  @Autowired
  public DataInitializer(UserDao userRepository, PasswordEncoder passwordEncoder, UserService userService) {
    this.passwordEncoder = passwordEncoder;
    this.userService = userService;
  }
  /**
   * Runs the data initialization logic at application startup.
   * Checks if the users "admin" and "mechanic" exist; if not, it creates them
   * with default credentials and stores them via {@link UserService}.
   *
   * @param args startup arguments passed by Spring Boot
   * @throws Exception if any user creation fails
   */
  @Override
  public void run(String... args) throws Exception {
    try {
      if (userService.findByUsername("admin") == null) {
        log.info("Creating Admin");
        User user = new User();
        user.setUsername("admin");
        user.setPassword(passwordEncoder.encode("admin"));
        user.setFirstName("Jonas");
        user.setLastName("Sanislo");
        user.setEmail("admin@gmail.com");
        user.setPhoneNumber(new PhoneNumber("420", "778009067"));
        user.setRole("ROLE_ADMIN");
        log.info("Saving Admin");
        userService.save(user);
      } else {
        log.info("Admin already exists");
      }
      if (userService.findByUsername("mechanic") == null) {
        log.info("Creating Mechanic");
        User user = new User();
        user.setUsername("mechanic");
        user.setPassword(passwordEncoder.encode("mechanic"));
        user.setFirstName("Robert");
        user.setLastName("Sanislo");
        user.setEmail("mechanic@gmail.com");
        user.setPhoneNumber(new PhoneNumber("420", "778009072"));
        user.setRole("ROLE_MECHANIC");
        log.info("Saving Mechanic");
        userService.save(user);
      } else {
        log.info("Mechanic already exists");
      }
    } catch (Exception e) {
      log.error(e.getMessage());
    }
  }
}
