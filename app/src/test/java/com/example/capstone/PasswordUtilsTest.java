package com.example.capstone;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.capstone.security.PasswordUtils;

import org.junit.Test;

//Task D unit test 2
public class PasswordUtilsTest {
    @Test
    public void hashVerify_roundTrip() {
        String salt = PasswordUtils.newSaltBase64();
        String hash = PasswordUtils.hashBase64("Secret123!".toCharArray(), salt);

        assertTrue(PasswordUtils.verify("Secret123!".toCharArray(), salt, hash));
        assertFalse(PasswordUtils.verify("Secret124!".toCharArray(), salt, hash));
    }
}
