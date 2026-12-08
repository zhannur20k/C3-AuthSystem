package model;

import java.util.EnumSet;
import java.util.Set;

public class Guest extends User {

    public Guest(String username, String passwordHash, String salt) {
        super(username, passwordHash, salt);
    }

    @Override
    public String getRoleName() {
        return "Гость";
    }

    @Override
    public Set<Permission> getPermissions() {
        return EnumSet.of(Permission.VIEW_PUBLIC_INFO);
    }
}