package model;

import java.util.EnumSet;
import java.util.Set;

public class Admin extends Moderator {

    public Admin(String username, String passwordHash, String salt) {
        super(username, passwordHash, salt);
    }

    @Override
    public String getRoleName() {
        return "Администратор";
    }

    @Override
    public Set<Permission> getPermissions() {
        Set<Permission> permissions = EnumSet.copyOf(super.getPermissions());
        permissions.add(Permission.VIEW_REPORTS);
        permissions.add(Permission.MANAGE_ROLES);
        permissions.add(Permission.DELETE_USERS);
        return permissions;
    }

    @Override
    public int getMaxFailedAttempts() {
        return 2;
    }
}