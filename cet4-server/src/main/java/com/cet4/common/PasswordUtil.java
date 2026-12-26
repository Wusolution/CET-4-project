package com.cet4.common;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * 密码工具：SHA-256(密码 + ":" + 用户名) —— 只做轻量哈希，
 * 个人学习项目够用；如需上生产请换成 BCrypt。
 */
public final class PasswordUtil {

    private PasswordUtil() {
    }

    public static String hash(String rawPassword, String username) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest((rawPassword + ":" + username).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static boolean matches(String rawPassword, String username, String storedHash) {
        return hash(rawPassword, username).equalsIgnoreCase(storedHash);
    }
}
