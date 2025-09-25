package com.ssafy.fintech.gifthub.global.common;

import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;

@Slf4j
public final class CursorTokenUtil {
    private static final Base64.Encoder ENC = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DEC = Base64.getUrlDecoder();
    private static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter ISO_DT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private CursorTokenUtil(){}

    public enum SortMode {
        LATEST, EXPIRY_ASC, PRICE_ASC, RECOMMENDATION
    }

    public record Payload(String mode, String k1, Long k2) {
        public CursorTokenUtil.SortMode modeEnum() {
            return CursorTokenUtil.SortMode.valueOf(mode);
        }
        public LocalDateTime k1AsDateTime(){
            validateModeForDateTime();
            return LocalDateTime.parse(k1, ISO_DT);
        }
        public LocalDate k1AsDate(){
            validateModeForDate();
            return LocalDate.parse(k1, ISO_DATE);
        }
        public int k1AsInt(){
            validateModeForInt();
            return Integer.parseInt(k1);
        }
        public double k1AsDouble(){
            validateModeForDouble();
            return Double.parseDouble(k1);
        }

        private void validateModeForDateTime() {
            if (!SortMode.LATEST.name().equals(mode)) {
                throw new IllegalStateException("k1AsDateTime() can only be called for LATEST mode, but current mode is: " + mode);
            }
        }

        private void validateModeForDate() {
            if (!SortMode.EXPIRY_ASC.name().equals(mode)) {
                throw new IllegalStateException("k1AsDate() can only be called for EXPIRY_ASC mode, but current mode is: " + mode);
            }
        }

        private void validateModeForInt() {
            if (!SortMode.PRICE_ASC.name().equals(mode)) {
                throw new IllegalStateException("k1AsInt() can only be called for PRICE_ASC mode, but current mode is: " + mode);
            }
        }

        private void validateModeForDouble() {
            if (!SortMode.RECOMMENDATION.name().equals(mode)) {
                throw new IllegalStateException("k1AsDouble() can only be called for RECOMMENDATION mode, but current mode is: " + mode);
            }
        }
    }

    public static String encodeLatest(LocalDateTime createdAt, Long id) {
        return encode(new Payload(SortMode.LATEST.name(), ISO_DT.format(createdAt), id));
    }
    public static String encodeExpiry(LocalDate expiresAt, Long id) {
        return encode(new Payload(SortMode.EXPIRY_ASC.name(), ISO_DATE.format(expiresAt), id));
    }
    public static String encodePrice(int price, Long id) {
        return encode(new Payload(SortMode.PRICE_ASC.name(), Integer.toString(price), id));
    }
    public static String encodeRecommendation(double score, Long id) {
        return encode(new Payload(SortMode.RECOMMENDATION.name(), Double.toString(score), id));
    }

    private static String encode(Payload p){
        String raw = String.join("|", p.mode(), p.k1(), String.valueOf(p.k2()));
        String encoded = ENC.encodeToString(raw.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        log.debug("Cursor encoded - Raw: '{}', Encoded: '{}'", raw, encoded);
        return encoded;
    }
    public static Payload decodeOrNull(String token){
        if (token == null || token.isBlank()) {
            log.debug("Cursor decode - Token is null or blank");
            return null;
        }

        log.debug("Cursor decode - Input token: '{}'", token);

        try {
            // Handle URL-safe base64 without padding
            String paddedToken = addPaddingIfNeeded(token);
            String raw = new String(DEC.decode(paddedToken), java.nio.charset.StandardCharsets.UTF_8);
            log.debug("Cursor decode - Decoded raw: '{}'", raw);

            String[] parts = raw.split("\\|", 3);
            if (parts.length != 3) {
                log.warn("Cursor decode - Invalid parts count: expected 3, got {}", parts.length);
                return null;
            }

            // validate mode and store result
            SortMode mode = SortMode.valueOf(parts[0]);
            Long id = Long.parseLong(parts[2]);

            // validate k1 format based on mode
            validateK1Format(parts[1], mode);

            Payload payload = new Payload(parts[0], parts[1], id);
            log.debug("Cursor decode - Successfully decoded to payload: mode={}, k1={}, k2={}",
                     payload.mode(), payload.k1(), payload.k2());

            return payload;
        } catch (Exception e) {
            log.warn("Cursor decode - Failed to decode token '{}': {}", token, e.getMessage(), e);
            return null;
        }
    }

    private static void validateK1Format(String k1, SortMode mode) {
        try {
            switch (mode) {
                case LATEST -> LocalDateTime.parse(k1, ISO_DT);
                case EXPIRY_ASC -> LocalDate.parse(k1, ISO_DATE);
                case PRICE_ASC -> Integer.parseInt(k1);
                case RECOMMENDATION -> Double.parseDouble(k1);
            }
            log.debug("Cursor decode - k1 format validation passed for mode {} with value '{}'", mode, k1);
        } catch (Exception e) {
            log.warn("Cursor decode - k1 format validation failed for mode {} with value '{}': {}", mode, k1, e.getMessage());
            throw e;
        }
    }

    private static String addPaddingIfNeeded(String token) {
        int padding = token.length() % 4;
        if (padding > 0) {
            return token + "=".repeat(4 - padding);
        }
        return token;
    }
}