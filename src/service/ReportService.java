package service;

import model.LoginAttempt;
import model.Permission;
import model.User;
import model.UserComparators;
import repository.AuditLog;
import repository.Repository;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class ReportService {

    private final Repository<User> users;
    private final AuditLog auditLog;

    public ReportService(Repository<User> users, AuditLog auditLog) {
        this.users = users;
        this.auditLog = auditLog;
    }

    public Map<String, Long> countByRole() {
        return users.findAll().stream()
                .collect(Collectors.groupingBy(User::getRoleName, TreeMap::new, Collectors.counting()));
    }

    public List<String> lockedUsers() {
        return users.findAll().stream()
                .filter(User::isLocked)
                .sorted()
                .map(User::getUsername)
                .toList();
    }

    public List<User> usersByFailedAttempts() {
        return users.findAll().stream()
                .filter(user -> user.getFailedAttempts() > 0)
                .sorted(UserComparators.BY_FAILED_ATTEMPTS)
                .toList();
    }

    public List<User> recentLogins(int limit) {
        return users.findAll().stream()
                .filter(user -> user.getLastLogin() != null)
                .sorted(UserComparators.BY_LAST_LOGIN)
                .limit(limit)
                .toList();
    }

    public List<Map.Entry<String, Long>> topFailedLogins(int limit) {
        return auditLog.findAll().stream()
                .filter(attempt -> !attempt.success())
                .collect(Collectors.groupingBy(LoginAttempt::username, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(limit)
                .toList();
    }

    public List<String> usersWithPermission(Permission permission) {
        return users.findAll().stream()
                .filter(user -> user.hasPermission(permission))
                .map(User::getUsername)
                .sorted()
                .toList();
    }
}
