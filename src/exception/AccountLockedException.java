package exception;

public class AccountLockedException extends AuthenticationException {
    public AccountLockedException(String username) {
        super("Аккаунт заблокирован: " + username);
    }
}
