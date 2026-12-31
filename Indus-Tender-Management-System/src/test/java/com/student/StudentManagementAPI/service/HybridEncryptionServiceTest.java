package com.student.StudentManagementAPI.service;

import org.junit.jupiter.api.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Arrays;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;
import javax.crypto.spec.OAEPParameterSpec;
import java.security.spec.MGF1ParameterSpec;
import javax.crypto.spec.PSource;

class HybridEncryptionServiceTest {

    @Test
    void shouldEncryptBidAndProtectItWithRsaKey() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair keyPair = generator.generateKeyPair();

        HybridEncryptionService service = new HybridEncryptionService();
        String originalBid = "750000";

        HybridEncryptionService.EncryptedBid result =
                service.encryptBid(originalBid, keyPair.getPublic());

        assertNotNull(result.getEncryptedAmount());
        assertNotNull(result.getWrappedAesKey());
        assertFalse(result.getEncryptedAmount().contains(originalBid));

        byte[] aesKeyBytes = unwrapKey(result.getWrappedAesKey(), keyPair);
        assertEquals(32, aesKeyBytes.length);

        byte[] combined = Base64.getDecoder().decode(result.getEncryptedAmount());
        byte[] iv = Arrays.copyOfRange(combined, 0, 12);
        byte[] encrypted = Arrays.copyOfRange(combined, 12, combined.length);

        Cipher aesCipher = Cipher.getInstance("AES/GCM/NoPadding");
        aesCipher.init(
                Cipher.DECRYPT_MODE,
                new SecretKeySpec(aesKeyBytes, "AES"),
                new GCMParameterSpec(128, iv));

        String decryptedBid = new String(
                aesCipher.doFinal(encrypted),
                StandardCharsets.UTF_8);

        assertEquals(originalBid, decryptedBid);
    }

    @Test
    void shouldGenerateDifferentKeysForDifferentBids() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair keyPair = generator.generateKeyPair();

        HybridEncryptionService service = new HybridEncryptionService();

        HybridEncryptionService.EncryptedBid first =
                service.encryptBid("750000", keyPair.getPublic());

        HybridEncryptionService.EncryptedBid second =
                service.encryptBid("750000", keyPair.getPublic());

        byte[] firstKey = unwrapKey(first.getWrappedAesKey(), keyPair);
        byte[] secondKey = unwrapKey(second.getWrappedAesKey(), keyPair);

        assertEquals(32, firstKey.length);
        assertEquals(32, secondKey.length);
        assertFalse(Arrays.equals(firstKey, secondKey));
    }

    private byte[] unwrapKey(String wrappedKey, KeyPair keyPair) throws Exception {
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
                keyPair.getPrivate(),
                oaepParams
        );

        return rsaCipher.doFinal(
                Base64.getDecoder().decode(wrappedKey));
    }
}
