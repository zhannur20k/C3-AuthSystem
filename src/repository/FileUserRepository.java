package repository;

import model.User;
import model.UserFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class FileUserRepository implements Repository<User> {

    private static final String SEPARATOR = ";";
    private static final int FIELD_COUNT = 7;

    private final Path file;
    private final Map<String, User> users = new LinkedHashMap<>();

    public FileUserRepository(Path file) {
        this.file = file;
        load();
    }

    @Override
    public void save(User user) {
        users.put(user.getUsername(), user);
        persist();
    }

    @Override
    public Optional<User> findById(String username) {
        return Optional.ofNullable(users.get(username));
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(users.values());
    }

    @Override
    public boolean delete(String username) {
        boolean removed = users.remove(username) != null;
        if (removed) {
            persist();
        }
        return removed;
    }

    @Override
    public boolean exists(String username) {
        return users.containsKey(username);
    }

    private void load() {
        if (!Files.exists(file)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                try {
                    User user = parse(line);
                    users.put(user.getUsername(), user);
                } catch (RuntimeException e) {
                    System.out.println("Пропущена повреждённая строка " + lineNumber + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Не удалось прочитать файл " + file + ": " + e.getMessage());
        }
    }

    private void persist() {
        List<String> lines = users.values().stream()
                .map(this::format)
                .toList();
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Не удалось сохранить файл " + file + ": " + e.getMessage());
        }
    }


    private User parse(String line) {
        String[] parts = line.split(SEPARATOR, -1);
        if (parts.length != FIELD_COUNT) {
            throw new IllegalArgumentException("ожидалось " + FIELD_COUNT + " полей, а их " + parts.length);
        }
        User user = UserFactory.create(parts[0], parts[1], parts[2], parts[3]);
        int failedAttempts = Integer.parseInt(parts[4]);
        boolean locked = Boolean.parseBoolean(parts[5]);
        LocalDateTime lastLogin = parts[6].isEmpty() ? null : LocalDateTime.parse(parts[6]);
        user.restoreState(failedAttempts, locked, lastLogin);
        return user;
    }

    private String format(User user) {
        return String.join(SEPARATOR,
                UserFactory.roleOf(user),
                user.getUsername(),
                user.getPasswordHash(),
                user.getSalt(),
                String.valueOf(user.getFailedAttempts()),
                String.valueOf(user.isLocked()),
                user.getLastLogin() == null ? "" : user.getLastLogin().toString());
    }
}
