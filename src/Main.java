import repository.AuditLog;
import repository.FileUserRepository;
import security.Sha256Hasher;
import service.AuthService;
import ui.ConsoleInput;
import ui.MainMenu;

import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        FileUserRepository repository = new FileUserRepository(Path.of("data", "users.csv"));
        AuditLog auditLog = new AuditLog(Path.of("data", "audit.csv"));
        AuthService auth = new AuthService(repository, new Sha256Hasher(), auditLog);
        auth.ensureDefaultAdmin();
        new MainMenu(auth, new ConsoleInput()).run();
    }
}