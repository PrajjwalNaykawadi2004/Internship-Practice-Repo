package com.student.StudentManagementAPI.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

@Service
public class AesEncryptionService {

    @Value("${app.encryption.aes-key}")
    private String secretKey;

    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH = 128;

    public String encrypt(String plainText) throws Exception {

        byte[] keyBytes = Base64.getDecoder()
                .decode(secretKey);

        System.out.println("AES key decoded length: " + keyBytes.length);

        if (keyBytes.length != 32) {
            throw new IllegalArgumentException(
                    "AES-256 requires a 32-byte key"
            );
        }

        byte[] iv = new byte[IV_LENGTH];
        new SecureRandom().nextBytes(iv);

        SecretKeySpec key =
                new SecretKeySpec(keyBytes, "AES");

        Cipher cipher =
                Cipher.getInstance("AES/GCM/NoPadding");

        GCMParameterSpec spec =
                new GCMParameterSpec(TAG_LENGTH, iv);

        cipher.init(Cipher.ENCRYPT_MODE, key, spec);

        byte[] encrypted =
                cipher.doFinal(plainText.getBytes(
                        java.nio.charset.StandardCharsets.UTF_8));

        byte[] combined = new byte[iv.length + encrypted.length];

        System.arraycopy(iv, 0, combined, 0, iv.length);
        System.arraycopy(encrypted, 0, combined,
                iv.length, encrypted.length);

        return Base64.getEncoder().encodeToString(combined);
    }

    public String decrypt(String encryptedText) throws Exception {

        byte[] keyBytes = Base64.getDecoder()
                .decode(secretKey);

        if (keyBytes.length != 32) {
            throw new IllegalArgumentException(
                    "AES-256 requires a 32-byte key"
            );
        }

        byte[] combined = Base64.getDecoder()
                .decode(encryptedText);

        byte[] iv = Arrays.copyOfRange(
                combined, 0, IV_LENGTH);

        byte[] encrypted = Arrays.copyOfRange(
                combined, IV_LENGTH, combined.length);

        SecretKeySpec key =
                new SecretKeySpec(keyBytes, "AES");

        Cipher cipher =
                Cipher.getInstance("AES/GCM/NoPadding");

        GCMParameterSpec spec =
                new GCMParameterSpec(TAG_LENGTH, iv);

        cipher.init(Cipher.DECRYPT_MODE, key, spec);

        byte[] decrypted = cipher.doFinal(encrypted);

        return new String(
                decrypted,
                java.nio.charset.StandardCharsets.UTF_8);
    }
}
