package model;

public enum Permission {
    VIEW_PUBLIC_INFO("Просмотр общей информации"),
    EDIT_OWN_PROFILE("Изменение своего профиля"),
    UNLOCK_USERS("Разблокировка пользователей"),
    VIEW_REPORTS("Просмотр отчётов"),
    MANAGE_ROLES("Изменение ролей"),
    DELETE_USERS("Удаление пользователей");

    private final String description;

    Permission(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}