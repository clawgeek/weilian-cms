package com.weilian.cms.wechat.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

/**
 * 微信签名工具：消息回调校验与 JS-SDK 签名均为字典序排序后 SHA1。
 */
public final class SignatureUtil {

    private SignatureUtil() {
    }

    public static String sha1(String... inputs) {
        String[] sorted = Arrays.copyOf(inputs, inputs.length);
        Arrays.sort(sorted);
        StringBuilder sb = new StringBuilder();
        for (String s : sorted) {
            if (s != null) {
                sb.append(s);
            }
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            byte[] hash = digest.digest(sb.toString().getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-1 算法不可用", e);
        }
    }

    /** JS-SDK 签名：按官方规则拼接 key=value 后 SHA1，不做字典排序。 */
    public static String sha1Raw(String raw) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            byte[] hash = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-1 算法不可用", e);
        }
    }

    public static boolean check(String signature, String token, String timestamp, String nonce, String encrypt) {
        String[] parts = encrypt == null
                ? new String[]{token, timestamp, nonce}
                : new String[]{token, timestamp, nonce, encrypt};
        return sha1(parts).equalsIgnoreCase(signature);
    }
}
