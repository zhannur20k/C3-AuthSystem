package ui;

import exception.AuthenticationException;
import exception.UserAlreadyExistsException;
import model.User;
import service.AuthService;
import service.ReportService;

public class MainMenu {

    private final AuthService auth;
    private final ReportService reports;
    private final ConsoleInput input;

    public MainMenu(AuthService auth, ReportService reports, ConsoleInput input) {
        this.auth = auth;
        this.reports = reports;
        this.input = input;
    }

    public void run() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("=== Система авторизации ===");
            System.out.println("1. Регистрация");
            System.out.println("2. Вход");
            System.out.println("0. Выход");
            int choice = input.readInt("Выберите пункт: ", 0, 2);
            switch (choice) {
                case 1 -> register();
                case 2 -> login();
                case 0 -> running = false;
            }
        }
        System.out.println("До свидания!");
    }

    private void register() {
        String username = input.readLine("Логин (3-20 символов, латиница, цифры, _): ");
        String password = input.readLine("Пароль (не короче 6 символов): ");
        try {
            User user = auth.register(username, password);
            System.out.println("Готово, зарегистрирован " + user);
        } catch (UserAlreadyExistsException | IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void login() {
        String username = input.readLine("Логин: ");
        String password = input.readLine("Пароль: ");
        try {
            User user = auth.login(username, password);
            System.out.println("Добро пожаловать, " + user);
            new UserMenu(auth, reports, input, user).run();
        } catch (AuthenticationException e) {
            System.out.println("Ошибка входа: " + e.getMessage());
        }
    }
}