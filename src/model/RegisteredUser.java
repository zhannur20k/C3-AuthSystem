package model;

import java.util.EnumSet;
import java.util.Set;

public class RegisteredUser extends User {

    public RegisteredUser(String username, String passwordHash, String salt) {
        super(username, passwordHash, salt);
    }

    @Override
    public String getRoleName() {
        return "Пользователь";
    }

    @Override
    public Set<Permission> getPermissions() {
        return EnumSet.of(Permission.VIEW_PUBLIC_INFO, Permission.EDIT_OWN_PROFILE);
    }
}