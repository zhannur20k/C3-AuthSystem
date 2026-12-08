package model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Set;

public abstract class User implements Comparable<User> {

    private final String username;
    private String passwordHash;
    private String salt;
    private int failedAttempts;
    private boolean locked;
    private LocalDateTime lastLogin;

    protected User(String username, String passwordHash, String salt) {
        if (username == null || !username.matches("[A-Za-z0-9_]{3,20}")) {
            throw new IllegalArgumentException(
                    "Логин: 3-20 символов, только латинские буквы, цифры и _");
        }
        this.username = username;
        changePassword(passwordHash, salt);
    }

    public abstract String getRoleName();

    public abstract Set<Permission> getPermissions();

    public int getMaxFailedAttempts() {
        return 3;
    }

    public boolean hasPermission(Permission permission) {
        return getPermissions().contains(permission);
    }

    public void registerFailedAttempt() {
        failedAttempts++;
        if (failedAttempts >= getMaxFailedAttempts()) {
            locked = true;
        }
    }

    public void registerSuccessfulLogin() {
        failedAttempts = 0;
        lastLogin = LocalDateTime.now();
    }

    public void unlock() {
        locked = false;
        failedAttempts = 0;
    }

    public final void changePassword(String newHash, String newSalt) {
        if (newHash == null || newHash.isBlank() || newSalt == null || newSalt.isBlank()) {
            throw new IllegalArgumentException("Хеш и соль не могут быть пустыми");
        }
        this.passwordHash = newHash;
        this.salt = newSalt;
    }

    public void restoreState(int failedAttempts, boolean locked, LocalDateTime lastLogin) {
        if (failedAttempts < 0) {
            throw new IllegalArgumentException("Число попыток не может быть отрицательным");
        }
        this.failedAttempts = failedAttempts;
        this.locked = locked;
        this.lastLogin = lastLogin;
    }

    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getSalt() { return salt; }
    public int getFailedAttempts() { return failedAttempts; }
    public boolean isLocked() { return locked; }
    public LocalDateTime getLastLogin() { return lastLogin; }

    @Override
    public int compareTo(User other) {
        return username.compareTo(other.username);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User other)) return false;
        return username.equals(other.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(username);
    }

    @Override
    public String toString() {
        return getRoleName() + ": " + username;
    }
}