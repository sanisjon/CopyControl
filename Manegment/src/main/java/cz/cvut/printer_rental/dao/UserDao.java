// filepath: /Users/spacjar/Dev/university-dev/sem3/ear/b6b36ear-semestralni-prace/cp2/backend/src/main/java/cz/cvut/printer_rental/dao/UserDao.java
package cz.cvut.printer_rental.dao;

import cz.cvut.printer_rental.model.PhoneNumber;
import cz.cvut.printer_rental.model.User;
import jakarta.persistence.NoResultException;
import org.springframework.stereotype.Repository;

import java.util.Objects;

@Repository
public class UserDao extends BaseDao<User> {
  public UserDao() {
    super(User.class);
  }

  public User findByUsername(String username) {
    Objects.requireNonNull(username);

    try {
      return em.createNamedQuery("User.findByUsername", User.class)
          .setParameter("username", username)
          .getSingleResult();
    } catch (NoResultException e) {
      return null;
    }
  }

  public User findByEmail(String email) {
    Objects.requireNonNull(email);

    try {
      return em.createNamedQuery("User.findByEmail", User.class)
          .setParameter("email", email)
          .getSingleResult();
    } catch (NoResultException e) {
      return null;
    }
  }

  public User findByTel(PhoneNumber phoneNumber) {
    Objects.requireNonNull(phoneNumber);

    try {
      return em.createNamedQuery("User.findByTel", User.class)
          .setParameter("phoneNumber", phoneNumber)
          .getSingleResult();
    } catch (NoResultException e) {
      return null;
    }
  }
}