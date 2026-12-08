package exception;

public class UserAlreadyExistsException extends Exception {
    public UserAlreadyExistsException(String username) {
        super("Пользователь уже существует: " + username);
    }
}
