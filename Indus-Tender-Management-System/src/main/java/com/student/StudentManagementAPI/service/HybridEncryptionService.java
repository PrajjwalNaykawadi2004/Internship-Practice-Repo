package com.student.StudentManagementAPI.service;

import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.nio.charset.StandardCharsets;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.util.Base64;
import java.security.PrivateKey;
import javax.crypto.spec.SecretKeySpec;
import javax.crypto.spec.OAEPParameterSpec;
import java.security.spec.MGF1ParameterSpec;
import javax.crypto.spec.PSource;

@Service
public class HybridEncryptionService {

    private static final int AES_KEY_SIZE = 256;
    private static final int GCM_IV_LENGTH = 12;
    private static final int GCM_TAG_LENGTH = 128;

    public EncryptedBid encryptBid(
            String bidAmount,
            PublicKey committeePublicKey) throws Exception {

        if (bidAmount == null || bidAmount.isBlank()) {
            throw new IllegalArgumentException("Bid amount cannot be empty");
        }

        if (committeePublicKey == null) {
            throw new IllegalArgumentException("Committee public key is required");
        }

        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
        keyGenerator.init(AES_KEY_SIZE);
        SecretKey aesKey = keyGenerator.generateKey();

        byte[] iv = new byte[GCM_IV_LENGTH];
        new SecureRandom().nextBytes(iv);

        Cipher aesCipher = Cipher.getInstance("AES/GCM/NoPadding");
        aesCipher.init(
                Cipher.ENCRYPT_MODE,
                aesKey,
                new GCMParameterSpec(GCM_TAG_LENGTH, iv));

        byte[] encryptedAmount = aesCipher.doFinal(
                bidAmount.getBytes(StandardCharsets.UTF_8));

        byte[] combined = new byte[iv.length + encryptedAmount.length];
        System.arraycopy(iv, 0, combined, 0, iv.length);
        System.arraycopy(encryptedAmount, 0, combined, iv.length,
                encryptedAmount.length);

        Cipher rsaCipher = Cipher.getInstance(
                "RSA/ECB/OAEPWithSHA-256AndMGF1Padding");

        OAEPParameterSpec oaepParams = new OAEPParameterSpec(
                "SHA-256",
                "MGF1",
                MGF1ParameterSpec.SHA256,
                PSource.PSpecified.DEFAULT
        );

        rsaCipher.init(
                Cipher.ENCRYPT_MODE,
                committeePublicKey,
                oaepParams
        );

        byte[] wrappedKey = rsaCipher.doFinal(aesKey.getEncoded());

        return new EncryptedBid(
                Base64.getEncoder().encodeToString(combined),
                Base64.getEncoder().encodeToString(wrappedKey));
    }

    public String decryptBid(
            String encryptedAmount,
            String wrappedAesKey,
            PrivateKey committeePrivateKey) throws Exception {

        if (committeePrivateKey == null) {
            throw new IllegalArgumentException(
                    "Committee private key is required");
        }

        byte[] encryptedData =
                Base64.getDecoder().decode(encryptedAmount);

        byte[] wrappedKey =
                Base64.getDecoder().decode(wrappedAesKey);

        Cipher rsaCipher = Cipher.getInstance(
                "RSA/ECB/OAEPWithSHA-256AndMGF1Padding");

        OAEPParameterSpec oaepParams = new OAEPParameterSpec(
                "SHA-256",
                "MGF1",
                MGF1ParameterSpec.SHA256,
                PSource.PSpecified.DEFAULT
        );

        rsaCipher.init(
                Cipher.DECRYPT_MODE,
                committeePrivateKey,
                oaepParams
        );

        byte[] aesKeyBytes = rsaCipher.doFinal(wrappedKey);

        SecretKey aesKey = new SecretKeySpec(aesKeyBytes, "AES");

        // Step 2: Extract IV
        byte[] iv = java.util.Arrays.copyOfRange(
                encryptedData, 0, GCM_IV_LENGTH);

        byte[] cipherText = java.util.Arrays.copyOfRange(
                encryptedData, GCM_IV_LENGTH, encryptedData.length);

        // Step 3: Decrypt using AES-GCM
        Cipher aesCipher = Cipher.getInstance("AES/GCM/NoPadding");

        aesCipher.init(
                Cipher.DECRYPT_MODE,
                aesKey,
                new GCMParameterSpec(GCM_TAG_LENGTH, iv));

        byte[] decrypted = aesCipher.doFinal(cipherText);

        return new String(decrypted, StandardCharsets.UTF_8);
    }

    public static class EncryptedBid {
        private final String encryptedAmount;
        private final String wrappedAesKey;

        public EncryptedBid(String encryptedAmount, String wrappedAesKey) {
            this.encryptedAmount = encryptedAmount;
            this.wrappedAesKey = wrappedAesKey;
        }

        public String getEncryptedAmount() {
            return encryptedAmount;
        }

        public String getWrappedAesKey() {
            return wrappedAesKey;
        }
    }
}
