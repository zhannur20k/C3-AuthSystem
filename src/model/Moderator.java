package model;

import java.util.EnumSet;
import java.util.Set;

public class Moderator extends RegisteredUser {

    public Moderator(String username, String passwordHash, String salt) {
        super(username, passwordHash, salt);
    }

    @Override
    public String getRoleName() {
        return "Модератор";
    }

    @Override
    public Set<Permission> getPermissions() {
        Set<Permission> permissions = EnumSet.copyOf(super.getPermissions());
        permissions.add(Permission.UNLOCK_USERS);
        return permissions;
    }
}