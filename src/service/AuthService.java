package service;

import exception.AccessDeniedException;
import exception.AccountLockedException;
import exception.AuthenticationException;
import exception.UserAlreadyExistsException;
import model.Admin;
import model.LoginAttempt;
import model.Permission;
import model.RegisteredUser;
import model.User;
import model.UserFactory;
import repository.AuditLog;
import repository.Repository;
import security.PasswordHasher;

import java.time.LocalDateTime;
import java.util.List;

public class AuthService {

    private static final int MIN_PASSWORD_LENGTH = 6;

    private final Repository<User> users;
    private final PasswordHasher hasher;
    private final AuditLog auditLog;

    public AuthService(Repository<User> users, PasswordHasher hasher, AuditLog auditLog) {
        this.users = users;
        this.hasher = hasher;
        this.auditLog = auditLog;
    }

    public void ensureDefaultAdmin() {
        if (users.findAll().isEmpty()) {
            String salt = hasher.generateSalt();
            users.save(new Admin("admin", hasher.hash("admin123", salt), salt));
        }
    }

    public User register(String username, String password) throws UserAlreadyExistsException {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Пароль должен быть не короче " + MIN_PASSWORD_LENGTH + " символов");
        }
        if (users.exists(username)) {
            throw new UserAlreadyExistsException(username);
        }
        String salt = hasher.generateSalt();
        User user = new RegisteredUser(username, hasher.hash(password, salt), salt);
        users.save(user);
        return user;
    }

    public User login(String username, String password) throws AuthenticationException {
        User user = users.findById(username)
                .orElseThrow(() -> new AuthenticationException("Неверный логин или пароль"));

        if (user.isLocked()) {
            recordAttempt(username, false);
            throw new AccountLockedException(username);
        }

        if (!hasher.verify(password, user.getSalt(), user.getPasswordHash())) {
            user.registerFailedAttempt();
            users.save(user);
            recordAttempt(username, false);
            if (user.isLocked()) {
                throw new AccountLockedException(username);
            }
            throw new AuthenticationException("Неверный логин или пароль");
        }

        user.registerSuccessfulLogin();
        users.save(user);
        recordAttempt(username, true);
        return user;
    }

    public void requirePermission(User actor, Permission permission) throws AccessDeniedException {
        if (!actor.hasPermission(permission)) {
            throw new AccessDeniedException("Нет права: " + permission.getDescription());
        }
    }

    public void unlockUser(User actor, String username) throws AccessDeniedException {
        requirePermission(actor, Permission.UNLOCK_USERS);
        User target = findExisting(username);
        target.unlock();
        users.save(target);
    }

    public void changeRole(User actor, String username, String newRole) throws AccessDeniedException {
        requirePermission(actor, Permission.MANAGE_ROLES);
        User old = findExisting(username);
        User updated = UserFactory.create(newRole, old.getUsername(), old.getPasswordHash(), old.getSalt());
        updated.restoreState(old.getFailedAttempts(), old.isLocked(), old.getLastLogin());
        users.save(updated);
    }

    public void deleteUser(User actor, String username) throws AccessDeniedException {
        requirePermission(actor, Permission.DELETE_USERS);
        if (actor.getUsername().equals(username)) {
            throw new IllegalArgumentException("Нельзя удалить самого себя");
        }
        findExisting(username);
        users.delete(username);
    }

    public List<LoginAttempt> getAttempts() {
        return auditLog.findAll();
    }

    private User findExisting(String username) {
        return users.findById(username)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден: " + username));
    }

    private void recordAttempt(String username, boolean success) {
        auditLog.record(new LoginAttempt(username, LocalDateTime.now(), success));
    }
}