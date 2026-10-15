package com.sameh.crm.backend.common;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public class TokenGenerator {

    private static final String ALGORITHM = "HmacSHA256";

    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();

    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();

    private byte[] secretKey;

    public TokenGenerator(byte[] secretKeyBytes) {
        Objects.requireNonNull(
                secretKeyBytes, "Secret key must not be null");
        this.secretKey = secretKeyBytes;
        if (secretKey.length < 32) {
            throw new IllegalArgumentException(
                    "Secret key must contain at least 32 bytes");
        }
    }

    public String generateToken(Map<String, String> parameters) {

        validateInputs(parameters);

        byte[] canonicalData = canonicalize(parameters);
        byte[] signature = sign(canonicalData, secretKey);

        return ENCODER.encodeToString(signature);
    }

    public boolean verifyToken(Map<String, String> parameters, String token) {
        if (parameters == null
                || parameters.isEmpty()
                || secretKey == null
                || secretKey.length == 0
                || token == null
                || token.isBlank()) {
            return false;
        }

        try {
            byte[] suppliedSignature = DECODER.decode(token);

            // HMAC-SHA-256 always produces a 32-byte signature.
            if (suppliedSignature.length != 32) {
                return false;
            }

            byte[] canonicalData = canonicalize(parameters);
            byte[] expectedSignature = sign(canonicalData, secretKey);

            return MessageDigest.isEqual(
                    expectedSignature,
                    suppliedSignature);
        } catch (IllegalArgumentException e) {
            // Malformed parameters or token encoding.
            return false;
        }
    }

    private byte[] canonicalize(Map<String, String> parameters) {
        try {
            ByteArrayOutputStream byteStream = new ByteArrayOutputStream();

            try (DataOutputStream output = new DataOutputStream(byteStream)) {

                // Sort keys regardless of the input Map implementation.
                Map<String, String> sortedParameters = new TreeMap<>(parameters);

                // Write the parameter count first.
                output.writeInt(sortedParameters.size());

                for (Map.Entry<String, String> entry : sortedParameters.entrySet()) {

                    writeField(output, entry.getKey());
                    writeField(output, entry.getValue());
                }
            }

            return byteStream.toByteArray();
        } catch (IOException e) {
            // ByteArrayOutputStream should not normally throw IOException.
            throw new IllegalStateException(
                    "Failed to canonicalize token parameters", e);
        }
    }

    private byte[] sign(byte[] data) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            SecretKeySpec keySpec = new SecretKeySpec(secretKey, ALGORITHM);

            mac.init(keySpec);

            return mac.doFinal(data);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(
                    "Failed to generate HMAC token", e);
        }
    }

    private void writeField(
            DataOutputStream output,
            String value) throws IOException {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);

        // Length-prefix each field to prevent ambiguous concatenation.
        output.writeInt(bytes.length);
        output.write(bytes);
    }

    private void validateInputs(
            Map<String, String> parameters) {
        Objects.requireNonNull(
                parameters, "Parameters must not be null");

        if (parameters.isEmpty()) {
            throw new IllegalArgumentException(
                    "Parameters must not be empty");
        }

        parameters.forEach((key, value) -> {
            if (key == null || key.isBlank()) {
                throw new IllegalArgumentException(
                        "Parameter keys must not be blank");
            }

            if (value == null) {
                throw new IllegalArgumentException(
                        "Parameter values must not be null");
            }
        });
    }
}
