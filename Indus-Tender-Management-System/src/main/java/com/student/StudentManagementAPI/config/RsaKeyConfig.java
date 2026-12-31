package com.student.StudentManagementAPI.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Configuration
public class RsaKeyConfig {

    @Value("${app.encryption.rsa.public-key-path}")
    private String publicKeyPath;

    @Value("${app.encryption.rsa.private-key-path}")
    private String privateKeyPath;

    @Bean(name = "committeePublicKey")
    public PublicKey committeePublicKey() {
        try {
            String pem = Files.readString(Path.of(publicKeyPath));
            String content = pem
                    .replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\s", "");

            byte[] keyBytes = Base64.getDecoder().decode(content);
            KeyFactory factory = KeyFactory.getInstance("RSA");

            return factory.generatePublic(
                    new X509EncodedKeySpec(keyBytes));

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Unable to load committee RSA public key.", e);
        }
    }

    @Bean(name = "committeePrivateKey")
    public PrivateKey committeePrivateKey() {
        try {
            String pem = Files.readString(Path.of(privateKeyPath));
            String content = pem
                    .replace("-----BEGIN PRIVATE KEY-----", "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replaceAll("\\s", "");

            byte[] keyBytes = Base64.getDecoder().decode(content);
            KeyFactory factory = KeyFactory.getInstance("RSA");

            return factory.generatePrivate(
                    new PKCS8EncodedKeySpec(keyBytes));

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Unable to load committee RSA private key.", e);
        }
    }
}