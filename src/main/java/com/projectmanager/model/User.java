package com.projectmanager.model;

import java.util.Locale;

public class User {

    public static final String CORPORATE_DOMAIN = "company.com";

    private Integer id;
    private final String email;
    private final String passwordHash;
    private final String fullName;
    private final Role role;

    public User(Integer id, String email, String passwordHash, String fullName, Role role) {
        this.id = id;
        this.email = email;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.role = role;
    }

    public User(String email, String passwordHash, String fullName, Role role) {
        this(null, email, passwordHash, fullName, role);
    }

<<<<<<< HEAD
    /** Перевіряє, що адреса має вигляд name@company.com. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    public static boolean isCorporateEmail(String email) {
        if (email == null) {
            return false;
        }
        String e = email.trim().toLowerCase(Locale.ROOT);
        int at = e.indexOf('@');
        return at > 0 && at == e.lastIndexOf('@') && e.substring(at + 1).equals(CORPORATE_DOMAIN);
    }

    public boolean validateDomain() {
        return isCorporateEmail(email);
    }

    public Integer getId()           { return id; }
    public void setId(int id)        { this.id = id; }
    public String getEmail()         { return email; }
    public String getPasswordHash()  { return passwordHash; }
    public String getFullName()      { return fullName; }
    public Role getRole()            { return role; }

    @Override
    public String toString() {
        return fullName + " <" + email + ">";
    }
}
