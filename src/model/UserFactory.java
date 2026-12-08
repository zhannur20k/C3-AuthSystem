package model;

public final class UserFactory {

    private UserFactory() {
    }

    public static User create(String role, String username, String passwordHash, String salt) {
        return switch (role) {
            case "Guest" -> new Guest(username, passwordHash, salt);
            case "RegisteredUser" -> new RegisteredUser(username, passwordHash, salt);
            case "Moderator" -> new Moderator(username, passwordHash, salt);
            case "Admin" -> new Admin(username, passwordHash, salt);
            default -> throw new IllegalArgumentException("Неизвестная роль: " + role);
        };
    }

    public static String roleOf(User user) {
        return user.getClass().getSimpleName();
    }
}