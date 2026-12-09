package ui;

import exception.AccessDeniedException;
import model.Permission;
import model.User;
import service.AuthService;
import service.ReportService;

import java.util.Map;

public class UserMenu {

    private final AuthService auth;
    private final ReportService reports;
    private final ConsoleInput input;
    private final User user;

    public UserMenu(AuthService auth, ReportService reports, ConsoleInput input, User user) {
        this.auth = auth;
        this.reports = reports;
        this.input = input;
        this.user = user;
    }

    public void run() {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println();
            System.out.println("=== " + user + " ===");
            System.out.println("1. Мой профиль");
            if (user.hasPermission(Permission.UNLOCK_USERS)) {
                System.out.println("2. Разблокировать пользователя");
            }
            if (user.hasPermission(Permission.MANAGE_ROLES)) {
                System.out.println("3. Изменить роль пользователя");
            }
            if (user.hasPermission(Permission.DELETE_USERS)) {
                System.out.println("4. Удалить пользователя");
            }
            if (user.hasPermission(Permission.VIEW_REPORTS)) {
                System.out.println("5. Отчёты");
            }
            System.out.println("0. Выйти из аккаунта");

            int choice = input.readInt("Выберите пункт: ", 0, 5);
            try {
                switch (choice) {
                    case 1 -> showProfile();
                    case 2 -> unlockUser();
                    case 3 -> changeRole();
                    case 4 -> deleteUser();
                    case 5 -> showReports();
                    case 0 -> loggedIn = false;
                }
            } catch (AccessDeniedException e) {
                System.out.println("Отказано: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
        System.out.println("Вы вышли из аккаунта");
    }

    private void showProfile() {
        System.out.println("Логин: " + user.getUsername());
        System.out.println("Роль: " + user.getRoleName());
        System.out.println("Права:");
        user.getPermissions().stream()
                .map(Permission::getDescription)
                .forEach(description -> System.out.println("  - " + description));
    }


    private void unlockUser() throws AccessDeniedException {
        String username = input.readLine("Кого разблокировать (логин): ");
        auth.unlockUser(user, username);
        System.out.println("Пользователь " + username + " разблокирован");
    }

    private void changeRole() throws AccessDeniedException {
        String username = input.readLine("Кому изменить роль (логин): ");
        System.out.println("Роли: Guest, RegisteredUser, Moderator, Admin");
        String role = input.readLine("Новая роль: ");
        auth.changeRole(user, username, role);
        System.out.println("Роль изменена");
    }

    private void deleteUser() throws AccessDeniedException {
        String username = input.readLine("Кого удалить (логин): ");
        auth.deleteUser(user, username);
        System.out.println("Пользователь " + username + " удалён");
    }

    private void showReports() throws AccessDeniedException {
        auth.requirePermission(user, Permission.VIEW_REPORTS);

        System.out.println();
        System.out.println("--- Пользователи по ролям ---");
        for (Map.Entry<String, Long> entry : reports.countByRole().entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue());
        }

        System.out.println("--- Заблокированные ---");
        System.out.println(reports.lockedUsers().isEmpty() ? "нет" : String.join(", ", reports.lockedUsers()));

        System.out.println("--- Больше всего ошибок подряд сейчас ---");
        reports.usersByFailedAttempts()
                .forEach(u -> System.out.println(u.getUsername() + ": " + u.getFailedAttempts()));

        System.out.println("--- Последние входы ---");
        reports.recentLogins(5)
                .forEach(u -> System.out.println(u.getUsername() + ": " + u.getLastLogin()));

        System.out.println("--- Неудачные входы за всё время (возможный подбор пароля) ---");
        reports.topFailedLogins(5)
                .forEach(e -> System.out.println(e.getKey() + ": " + e.getValue()));

        System.out.println("--- Кто может разблокировать ---");
        System.out.println(String.join(", ", reports.usersWithPermission(Permission.UNLOCK_USERS)));
    }
}