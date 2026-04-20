import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordVerifier {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String password = "admin123";
        String hash = "$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi";

        boolean matches = encoder.matches(password, hash);
        System.out.println("Password 'admin123' matches hash: " + matches);

        // Generate a new hash for comparison
        String newHash = encoder.encode(password);
        System.out.println("New hash for 'admin123': " + newHash);
        System.out.println("New hash matches itself: " + encoder.matches(password, newHash));
    }
}