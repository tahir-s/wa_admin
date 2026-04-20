import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GenerateHash {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String rawPassword = "admin123";
        String encodedPassword = encoder.encode(rawPassword);
        System.out.println("BCrypt hash of 'admin123': " + encodedPassword);
        System.out.println("Verification test: " + encoder.matches(rawPassword, encodedPassword));
    }
}
