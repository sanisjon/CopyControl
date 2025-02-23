package cz.cvut.printer_rental.model;

public enum Role {
  ADMIN("ROLE_ADMIN"), MECHANIC("ROLE_MECHANIC"), SUPER_ADMIN("ROLE_SUPER_ADMIN");

  private final String name;

  Role(String name) {
    this.name = name;
  }

  @Override
  public String toString() {
    return name;
  }

  public static Role setRole(String roleName) {
    for (Role role : Role.values()) {
      if (role.name.equalsIgnoreCase(roleName)) {
        return role;
      }
    }
    throw new IllegalArgumentException("No role found with name: " + roleName);
  }
}