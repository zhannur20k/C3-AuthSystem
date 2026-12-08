package ui;

public class MainMenu {

    private final ConsoleInput input = new ConsoleInput();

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
                case 1 -> System.out.println("Регистрация пока не готова");
                case 2 -> System.out.println("Вход пока не готов");
                case 0 -> running = false;
            }
        }
        System.out.println("До свидания!");
    }
}