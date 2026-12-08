package model;

import java.time.LocalDateTime;

public record LoginAttempt(String username, LocalDateTime time, boolean success) {

    public LoginAttempt {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Логин в записи журнала не может быть пустым");
        }
        if (time == null) {
            throw new IllegalArgumentException("Время попытки обязательно");
        }
    }
}