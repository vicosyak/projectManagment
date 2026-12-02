package com.projectmanager.service;

import com.projectmanager.dao.UserRepository;
import com.projectmanager.model.Role;
import com.projectmanager.model.User;

import java.util.Locale;
import java.util.Optional;

public class AuthService {

    private static final int MIN_PASSWORD_LENGTH = 6;

    private final UserRepository users;

    public AuthService(UserRepository users) {
        this.users = users;
    }

<<<<<<< HEAD
    /**
     * Вхід користувача. Спершу перевіряється корпоративний домен (User.validateDomain());
     * якщо облікового запису ще немає, він створюється автоматично (перший вхід).
     */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
    public User login(String email, String password) throws AuthException {
        String normalized = normalize(email);
        requireCorporateDomain(normalized);
        if (password == null || password.isEmpty()) {
            throw new AuthException("Введіть пароль");
        }
        Optional<User> existing = users.findByEmail(normalized);
        if (existing.isPresent()) {
            if (!PasswordHasher.verify(password, existing.get().getPasswordHash())) {
                throw new AuthException("Невірний email або пароль");
            }
            return existing.get();
        }
        return register(normalized, password, nameFromEmail(normalized), Role.MEMBER);
    }

    public User register(String email, String password, String fullName, Role role) throws AuthException {
        String normalized = normalize(email);
        requireCorporateDomain(normalized);
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new AuthException("Пароль має містити щонайменше " + MIN_PASSWORD_LENGTH + " символів");
        }
        if (users.findByEmail(normalized).isPresent()) {
            throw new AuthException("Користувач із такою поштою вже існує");
        }
        return users.save(new User(normalized, PasswordHasher.hash(password), fullName, role));
    }

    private static void requireCorporateDomain(String email) throws InvalidDomainException {
        User probe = new User(email, "", "", Role.MEMBER);
        if (!probe.validateDomain()) {
            throw new InvalidDomainException();
        }
    }

    private static String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private static String nameFromEmail(String email) {
        String local = email.substring(0, email.indexOf('@'));
        return Character.toUpperCase(local.charAt(0)) + local.substring(1);
    }
}
