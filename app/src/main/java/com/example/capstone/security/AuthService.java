package com.example.capstone.security;

import com.example.capstone.DAO.userDAO;
import com.example.capstone.entities.User;

import java.util.Set;
import java.util.regex.Pattern;


public class AuthService {
    private static final int MAX_FAILED = 5;
    private static final long LOCK_MS = 5 * 60_000L; // 5 minutes
    private static final Pattern PWD_COMPLEX = Pattern.compile(
            "^(?=\\S+$)(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,64}$"
    );

    private static final Set<String> COMMON_BAD = Set.of(
            "password", "password1", "123456", "12345678", "qwerty", "letmein", "admin", "welcome", "abcdefg"
    );
    private final userDAO dao;

    public AuthService(userDAO dao) {
        this.dao = dao;
    }

    public static boolean isPasswordStrong(String username, char[] password) {
        if (password == null) return false;
        String pw = new String(password);
        if (!PWD_COMPLEX.matcher(pw).matches()) return false;

        if (username != null) {
            String u = username.trim().toLowerCase();
            if (u.length() >= 3 && pw.toLowerCase().contains(u)) return false;
        }

        if (COMMON_BAD.contains(pw.toLowerCase())) return false;

        return true;
    }

    public boolean signUp(String rawUsername, char[] password) {
        String username = rawUsername == null ? "" : rawUsername.trim().toLowerCase();

        if (username.isEmpty()) return false;

        if (!isPasswordStrong(username, password)) return false;

        if (dao.findByUsername(username) != null) return false;

        String salt = PasswordUtils.newSaltBase64();
        String hash = PasswordUtils.hashBase64(password, salt);

        com.example.capstone.entities.User u = new com.example.capstone.entities.User();
        u.username = username;
        u.salt = salt;
        u.passwordHash = hash;
        u.failedAttempts = 0;
        u.lockedUntil = 0;
        dao.insert(u);
        return true;
    }

    public boolean login(String rawUsername, char[] password) {
        long now = System.currentTimeMillis();
        if (rawUsername == null || password == null) return false;

        String username = rawUsername.trim().toLowerCase();
        User u = dao.findByUsername(username);
        if (u == null) return false;

        if (u.lockedUntil > now) return false;

        boolean ok = PasswordUtils.verify(password, u.salt, u.passwordHash);
        if (ok) {
            u.failedAttempts = 0;
            u.lockedUntil = 0;
            dao.update(u);
            return true;
        } else {
            u.failedAttempts += 1;
            if (u.failedAttempts >= MAX_FAILED) {
                u.lockedUntil = now + LOCK_MS;
                u.failedAttempts = 0;
            }
            dao.update(u);
            return false;
        }
    }

}
