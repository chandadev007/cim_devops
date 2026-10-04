package com.main.utils;

import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Component;

@Component
public class HmacJsonSigner {
    private static final String ALGORITHM = "HmacSHA256";

    public String sign(String secretKey, String jsonPayload)
            throws NoSuchAlgorithmException, InvalidKeyException {
        Mac mac = Mac.getInstance(ALGORITHM);
        mac.init(new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), ALGORITHM));
        byte[] rawHmac = mac.doFinal(jsonPayload.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(rawHmac);
    }

    public boolean verify(String secretKey, String jsonPayload, String receivedSignatureBase64)
            throws NoSuchAlgorithmException, InvalidKeyException {
        String expectedSignatureBase64 = sign(secretKey, jsonPayload);

        // Crucial: MessageDigest.isEqual executes in constant time to prevent timing
        // attacks
        System.out.println(jsonPayload);
        return MessageDigest.isEqual(
                expectedSignatureBase64.getBytes(StandardCharsets.UTF_8),
                receivedSignatureBase64.getBytes(StandardCharsets.UTF_8));
    }
}