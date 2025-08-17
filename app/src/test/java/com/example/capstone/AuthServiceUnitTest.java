package com.example.capstone;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.example.capstone.DAO.userDAO;
import com.example.capstone.entities.User;
import com.example.capstone.security.AuthService;

import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

//Task D unit test 1
public class AuthServiceUnitTest {

    private FakeUserDao dao;
    private AuthService auth;

    @Before
    public void setUp() {
        dao = new FakeUserDao();
        auth = new AuthService(dao);
    }

    @Test
    public void signUp_duplicate_and_lockout_flow() {
        // sign up succeeds
        assertTrue(auth.signUp("tester", "StrongPass1!".toCharArray()));
        assertNotNull(dao.findByUsername("tester"));

        // duplicate username rejected
        assertFalse(auth.signUp("tester", "AnotherPass1!".toCharArray()));

        // login works with correct password
        assertTrue(auth.login("tester", "StrongPass1!".toCharArray()));

        // 5 bad attempts > lockout
        for (int i = 0; i < 5; i++) {
            assertFalse(auth.login("tester", "WrongPass1!".toCharArray()));
        }
        User u = dao.findByUsername("tester");
        assertTrue("should be locked", u.lockedUntil > System.currentTimeMillis());

        // while locked, even the right password fails
        assertFalse(auth.login("tester", "StrongPass1!".toCharArray()));
    }

    static class FakeUserDao implements userDAO {
        final Map<String, User> map = new HashMap<>();
        long nextId = 1;

        private static User copy(User s) {
            User d = new User();
            d.id = s.id;
            d.username = s.username;
            d.passwordHash = s.passwordHash;
            d.salt = s.salt;
            d.failedAttempts = s.failedAttempts;
            d.lockedUntil = s.lockedUntil;
            return d;
        }

        @Override
        public long insert(User u) {
            if (map.containsKey(u.username)) throw new RuntimeException("duplicate");
            u.id = nextId++;
            map.put(u.username, copy(u));
            return u.id;
        }

        @Override
        public User findByUsername(String username) {
            User u = map.get(username);
            return u == null ? null : copy(u);
        }

        @Override
        public void update(User u) {
            map.put(u.username, copy(u));
        }
    }
}
