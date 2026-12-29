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
        rsaCipher.init(Cipher.ENCRYPT_MODE, committeePublicKey);

        byte[] wrappedKey = rsaCipher.doFinal(aesKey.getEncoded());

        return new EncryptedBid(
                Base64.getEncoder().encodeToString(combined),
                Base64.getEncoder().encodeToString(wrappedKey));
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
