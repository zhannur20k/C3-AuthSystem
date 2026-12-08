package model;

import java.util.Comparator;

public final class UserComparators {

    private UserComparators() {
    }

    public static final Comparator<User> BY_FAILED_ATTEMPTS =
            Comparator.comparingInt(User::getFailedAttempts).reversed();

    public static final Comparator<User> BY_LAST_LOGIN =
            Comparator.comparing(User::getLastLogin,
                    Comparator.nullsLast(Comparator.reverseOrder()));
}