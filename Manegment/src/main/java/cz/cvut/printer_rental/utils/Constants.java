package cz.cvut.printer_rental.utils;

import cz.cvut.printer_rental.model.Role;

public final class Constants {

  /**
   * Default user role.
   */
  public static final Role DEFAULT_ROLE = Role.MECHANIC;

  /**
   * Username login form parameter.
   */
  public static final String USERNAME_PARAM = "username";

  private Constants() {
    throw new AssertionError();
  }
}
