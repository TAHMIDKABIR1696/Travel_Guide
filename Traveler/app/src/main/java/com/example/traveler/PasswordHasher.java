package com.example.traveler;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.util.Locale;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Turns a password into a scrambled value (a "hash") that cannot be turned back.
 * We never store the real password, only the salt and the hash.
 */
public class PasswordHasher {

    private static final int ITERATIONS = 100000;
    private static final int KEY_LENGTH_BITS = 256;

    /** Returns the hash, or null if the phone does not support the algorithm. */
    public static byte[] hash(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
            return factory.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            return null;
        }
    }

    /** True if this password produces the stored hash. */
    public static boolean matches(String password, byte[] salt, byte[] expectedHash) {
        byte[] actualHash = hash(password, salt);
        return actualHash != null && MessageDigest.isEqual(actualHash, expectedHash);
    }

    public static String toHex(byte[] bytes) {
        StringBuilder text = new StringBuilder();
        for (byte b : bytes) {
            text.append(String.format(Locale.ROOT, "%02x", b));
        }
        return text.toString();
    }

    /** Returns an empty array if the text is not valid hex. */
    public static byte[] fromHex(String hex) {
        if (hex == null || hex.length() % 2 != 0) return new byte[0];
        byte[] bytes = new byte[hex.length() / 2];
        try {
            for (int i = 0; i < bytes.length; i++) {
                bytes[i] = (byte) Integer.parseInt(hex.substring(i * 2, i * 2 + 2), 16);
            }
        } catch (NumberFormatException e) {
            return new byte[0];
        }
        return bytes;
    }
}