package repository;

import model.LoginAttempt;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AuditLog {

    private static final String SEPARATOR = ";";

    private final Path file;
    private final List<LoginAttempt> attempts = new ArrayList<>();

    public AuditLog(Path file) {
        this.file = file;
        load();
    }

    public void record(LoginAttempt attempt) {
        attempts.add(attempt);
        append(attempt);
    }

    public List<LoginAttempt> findAll() {
        return List.copyOf(attempts);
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
                    attempts.add(parse(line));
                } catch (RuntimeException e) {
                    System.out.println("Журнал: пропущена повреждённая строка " + lineNumber);
                }
            }
        } catch (IOException e) {
            System.out.println("Не удалось прочитать журнал " + file + ": " + e.getMessage());
        }
    }

    private void append(LoginAttempt attempt) {
        String line = attempt.username() + SEPARATOR + attempt.time() + SEPARATOR + attempt.success()
                + System.lineSeparator();
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            Files.writeString(file, line, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.out.println("Не удалось записать в журнал " + file + ": " + e.getMessage());
        }
    }

    private LoginAttempt parse(String line) {
        String[] parts = line.split(SEPARATOR, -1);
        if (parts.length != 3) {
            throw new IllegalArgumentException("ожидалось 3 поля");
        }
        return new LoginAttempt(parts[0], LocalDateTime.parse(parts[1]), Boolean.parseBoolean(parts[2]));
    }
}
