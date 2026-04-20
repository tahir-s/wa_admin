package com.wa.admin.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordHashGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String rawPassword = "admin123";
        String encodedPassword = encoder.encode(rawPassword);
        System.out.println("Encoded password for 'admin123': " + encodedPassword);
        
        // Verify it works
        boolean matches = encoder.matches(rawPassword, encodedPassword);
        System.out.println("Verification (should be true): " + matches);
    }
}
