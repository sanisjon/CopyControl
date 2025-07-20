package cz.cvut.printer_rental.service;

import cz.cvut.printer_rental.dao.BaseDao;
import cz.cvut.printer_rental.dao.UserDao;
import cz.cvut.printer_rental.exception.DuplicatePropertyException;
import cz.cvut.printer_rental.model.User;
import cz.cvut.printer_rental.security.SecurityUtils;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.NoResultException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class UserService extends AbstractCrudService<User> {
  private static final Logger logger = LoggerFactory.getLogger(UserService.class);

  private final UserDao userDao;
  private final PasswordEncoder passwordEncoder;

  @Autowired
  public UserService(UserDao userDao, PasswordEncoder passwordEncoder) {
    this.userDao = userDao;
    this.passwordEncoder = passwordEncoder;
  }

  /**
   * Provides the DAO object used for accessing and performing operations related to the User entity.
   *
   * @return the DAO instance for User entities.
   */
  @Override
  @Transactional
  protected BaseDao<User> selfDao() {
    return userDao;
  }

  /**
   * Saves the given User entity to the database after performing validations.
   *
   * @param entity the User entity to be saved. Must not be null and should not contain duplicate properties.
   * @throws DuplicatePropertyException if a duplicate property is detected in the User entity.
   * @throws Exception if an unexpected error occurs during the save operation.
   */
  @Override
  public void save(User entity) {
    try {
      checkForDuplicates(entity);
      super.save(entity);
    } catch (DuplicatePropertyException e) {
      logger.warn(e.getMessage());
      throw new DuplicatePropertyException(e.getMessage());
    } catch (Exception e) {
      logger.error(e.getMessage());
      throw e;
    }
  }

  /**
   * Retrieves a User entity by its unique identifier.
   *
   * @param id the unique identifier of the User entity to be retrieved.
   * @return the User entity if found, or {@code null} if an exception occurs
   *         or if no entity is found with the specified identifier.
   */
  @Override
  @Transactional
  public User findById(Integer id) {
    try {
      return super.findById(id);
    } catch (Exception e) {
      logger.error(e.getMessage());
      return null;
    }
  }

  /**
   * Retrieves all the User entities from the database.
   *
   * @return a list of all User entities, or {@code null} if an exception occurs during retrieval.
   */
  @Override
  @Transactional
  public List<User> findAll() {
    try {
      return super.findAll();
    } catch (Exception e) {
      logger.error(e.getMessage());
      return null;
    }
  }

  /**
   * Updates the specified User entity in the database. This method checks for
   * duplicate properties before updating the entity. If duplicates are found,
   * a DuplicatePropertyException is thrown. In case of any other issue, an
   * EntityNotFoundException is thrown.
   *
   * @param entity the User entity to be updated
   * @throws DuplicatePropertyException if duplicate properties are detected
   * @throws EntityNotFoundException if the entity cannot be found or another issue occurs
   */
  @Override
  @Transactional
  public void update(User entity) {
    try {
      checkForDuplicates(entity);
      super.update(entity);
    } catch (DuplicatePropertyException e) {
      logger.warn(e.getMessage());
      throw new DuplicatePropertyException(e.getMessage());
    } catch (Exception e) {
      logger.error(e.getMessage());
      throw new EntityNotFoundException(e.getMessage());
    }
  }

  /**
   * Deletes a given {@code User} entity. Attempts to remove the entity
   * using the base class delete method and handles any exceptions that occur
   * during the deletion process by logging the error and throwing an
   * {@code EntityNotFoundException}.
   *
   * @param entity the {@code User} entity to be deleted. Must not be null.
   * @throws EntityNotFoundException if an error occurs during deletion and the entity cannot be found.
   */
  @Override
  @Transactional
  public void delete(User entity) {
    try {
      super.delete(entity);
    } catch (Exception e) {
      logger.error(e.getMessage());
      throw new EntityNotFoundException(e.getMessage());
    }
  }

  /**
   * Retrieves the current authenticated user from the security context.
   * This method operates in a read-only transactional context.
   *
   * @return the current {@code User} if available; {@code null} if an error occurs
   *         or no authenticated user is found.
   */
  @Transactional(readOnly = true)
  public User getCurentUser() {
    try {
      return SecurityUtils.getCurrentUser();
    } catch (Exception e) {
      logger.error(e.getMessage());
      return null;
    }
  }

  /**
   * Finds a user by their username.
   *
   * @param username the username of the user to be retrieved; must not be null.
   * @return the {@code User} object associated with the given username, or {@code null} if no user is found
   *         or an error occurs during the process.
   */
  @Transactional
  public User findByUsername(String username) {
    try {
      return userDao.findByUsername(username);
    } catch (EmptyResultDataAccessException e) {
      logger.warn("Empty result");
      return null;
    } catch (NoResultException e) {
      logger.warn("No user found with username: {}", username, e);
      return null;
    } catch (Exception e) {
      logger.error("Error occurred while finding user by username: {}", username, e);
      return null;
    }
  }

  /**
   * Finds and retrieves a user based on the specified email address.
   *
   * @param email the email address used to find the user; must not be null
   * @return the {@link User} associated with the provided email address, or {@code null} if no user is found
   */
  @Transactional
  public User findByEmail(String email) {
    Objects.requireNonNull(email);
    try {
      return userDao.findByEmail(email);
    } catch (NoResultException e) {
      logger.warn("No user found with email: {}", email);
    } catch (Exception e) {
      logger.error("Error occurred while finding user by email: {}", email, e);
    }
    return null;
  }

  /**
   * Changes the role of a user identified by their user ID.
   *
   * @param userID the unique identifier of the user whose role is to be changed; must not be null
   * @param role the new role to assign to the user; must not be null
   * @throws NullPointerException if {@code userID} or {@code role} is null
   * @throws EntityNotFoundException if the user with the given {@code userID} does not exist
   * @throws RuntimeException if an unexpected error occurs during the role update process
   */
  @Transactional
  public void changeRole(Integer userID, String role) {
    Objects.requireNonNull(userID);
    Objects.requireNonNull(role);

    try {
      User user = userDao.find(userID);
      user.setRole(role);
      userDao.update(user);
    } catch (EntityNotFoundException e) {
      logger.warn("No user found with ID: {}", userID);
      throw new EntityNotFoundException(e.getMessage());
    } catch (Exception e) {
      logger.error("Error occurred while changing role for user with ID: {}", userID, e);
      throw new RuntimeException(e);
    }
  }

  /**
   * Changes the password for a user with the specified ID.
   *
   * @param userId   the ID of the user whose password is to be changed; must not be null
   * @param password the new password to be set for the user
   * @throws EntityNotFoundException if the user with the specified ID is not found
   * @throws RuntimeException        if any other error occurs while changing the password
   */
  @Transactional
  public void changePassword(Integer userId, String password) {
    Objects.requireNonNull(userId);
    try {
      User user = userDao.find(userId);
      user.setPassword(password);
      user.encodePassword(passwordEncoder);
      userDao.update(user);
    } catch (EntityNotFoundException e) {
      logger.warn("changePassword:{}", String.valueOf(e));
      throw new EntityNotFoundException(e.getMessage());
    } catch (Exception e) {
      logger.error("Error occurred while changing password for user with ID: {}", userId, e);
      throw new RuntimeException(e);
    }
  }

  /**
   * Checks for duplicates in the system for the given user entity.
   * This method validates if there are existing users with the same email, username, or phone number.
   * If duplicates are found (other than the entity itself), a {@link DuplicatePropertyException} is thrown.
   *
   * @param entity The user entity to check for duplicates. Must not be {@code null}.
   * @throws NullPointerException if the entity is {@code null}.
   * @throws DuplicatePropertyException if a duplicate email, username, or phone number is found.
   */
  private void checkForDuplicates(User entity) {
    Objects.requireNonNull(entity);

    // Check duplicate email
    User existingUserByEmail = null;
    try {
      existingUserByEmail = userDao.findByEmail(entity.getEmail());
    } catch (Exception e) {
      logger.info("No duplicity found for email: {}", entity.getEmail());
    }

    if (existingUserByEmail != null && !existingUserByEmail.getId().equals(entity.getId())) {
      throw new DuplicatePropertyException("User with email " + entity.getEmail() + " already exists.");
    }

    // Check duplicate username
    User existingUserByUsername = null;
    try {
      existingUserByUsername = userDao.findByUsername(entity.getUsername());
    } catch (Exception e) {
      logger.info("No duplicity found for username: {}", entity.getUsername());
    }

    if (existingUserByUsername != null && !existingUserByUsername.getId().equals(entity.getId())) {
      throw new DuplicatePropertyException("User with username " + entity.getUsername() + " already exists.");
    }

    // Check duplicate phone number
    User existingUserByPhone = null;
    try {
      existingUserByPhone = userDao.findByTel(entity.getPhoneNumber());
    } catch (Exception e) {
      logger.info("No duplicity found for phone number: {}", entity.getPhoneNumber());
    }

    if (existingUserByPhone != null && !existingUserByPhone.getId().equals(entity.getId())) {
      throw new DuplicatePropertyException("User with phone number " + entity.getPhoneNumber() + " already exists.");
    }
  }
}