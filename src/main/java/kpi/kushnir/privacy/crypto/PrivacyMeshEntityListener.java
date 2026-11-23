package kpi.kushnir.privacy.crypto;

import jakarta.persistence.*;
import kpi.kushnir.privacy.annotations.CryptoShredded;
import kpi.kushnir.privacy.annotations.DataOwner;
import kpi.kushnir.privacy.security.SecurityContextHelper;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;

@Component
public class PrivacyMeshEntityListener {

    private static KmsClient kmsClient;
    private static EncryptionUtils encryptionUtils;

    public PrivacyMeshEntityListener() {}

    public static void setDependencies(KmsClient kms, EncryptionUtils utils) {
        kmsClient = kms;
        encryptionUtils = utils;
    }

    @PrePersist
    @PreUpdate
    public void encryptFields(Object entity) {
        if (kmsClient == null || encryptionUtils == null) {
            throw new IllegalStateException("PrivacyMeshEntityListener dependencies are not initialized!");
        }
        String ownerPseudonym = resolveOwnerPseudonym(entity);
        String dek = kmsClient.getDekForPseudonym(ownerPseudonym);

        for (Field field : entity.getClass().getDeclaredFields()) {
            if (field.isAnnotationPresent(CryptoShredded.class) && field.getType().equals(String.class)) {
                field.setAccessible(true);
                try {
                    String plainText = (String) field.get(entity);
                    if (plainText != null && !plainText.startsWith("[")) {
                        field.set(entity, encryptionUtils.encrypt(plainText, dek));
                    }
                } catch (IllegalAccessException e) {
                    throw new RuntimeException("Failed to access @CryptoShredded field during encryption", e);
                }
            }
        }
    }

    @PostLoad
    @PostPersist
    @PostUpdate
    public void decryptFields(Object entity) {
        if (kmsClient == null || encryptionUtils == null) {
            return;
        }
        String ownerPseudonym = resolveOwnerPseudonym(entity);

        for (Field field : entity.getClass().getDeclaredFields()) {
            if (field.isAnnotationPresent(CryptoShredded.class) && field.getType().equals(String.class)) {
                field.setAccessible(true);
                try {
                    String cipherText = (String) field.get(entity);
                    if (cipherText != null) {
                        String dek = kmsClient.getDekForPseudonym(ownerPseudonym);
                        field.set(entity, encryptionUtils.decrypt(cipherText, dek));
                    }
                } catch (KeyRevokedException e) {
                    try {
                        field.set(entity, "[DATA_SHREDDED]");
                    } catch (IllegalAccessException ex) {
                        throw new RuntimeException("Failed to read @DataOwner field", e);
                    }
                } catch (Exception e) {
                    try {
                        field.set(entity, "[ENCRYPTED_DATA_UNAVAILABLE]");
                    } catch (IllegalAccessException ex) {
                        throw new RuntimeException("Failed to read @DataOwner field", e);
                    }
                }
            }
        }
    }

    private String resolveOwnerPseudonym(Object entity) {
        for (Field field : entity.getClass().getDeclaredFields()) {
            if (field.isAnnotationPresent(DataOwner.class)) {
                field.setAccessible(true);
                try {
                    Object value = field.get(entity);
                    if (value != null && !value.toString().isBlank()) {
                        return value.toString();
                    }
                } catch (IllegalAccessException e) {
                    throw new RuntimeException("Failed to read @DataOwner field", e);
                }
            }
        }
        return SecurityContextHelper.getCurrentUserPseudonym();
    }
}
