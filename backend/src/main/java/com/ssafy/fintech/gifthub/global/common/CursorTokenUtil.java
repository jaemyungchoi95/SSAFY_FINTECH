package com.ssafy.fintech.gifthub.global.common;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;

public final class CursorTokenUtil {
    private static final Base64.Encoder ENC = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DEC = Base64.getUrlDecoder();
    private static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter ISO_DT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private CursorTokenUtil(){}

    public enum SortMode {
        LATEST, EXPIRY_ASC, PRICE_ASC
    }

    public record Payload(String mode, String k1, Long k2) {
        public CursorTokenUtil.SortMode modeEnum() {
            return CursorTokenUtil.SortMode.valueOf(mode);
        }
        public LocalDateTime k1AsDateTime(){
            return LocalDateTime.parse(k1, ISO_DT);
        }
        public LocalDate k1AsDate(){
            return LocalDate.parse(k1, ISO_DATE);
        }
        public int k1AsInt(){
            return Integer.parseInt(k1);
        }
    }

    public static String encodeLatest(LocalDateTime modifiedAt, Long id) {
        return encode(new Payload(SortMode.LATEST.name(), ISO_DT.format(modifiedAt), id));
    }
    public static String encodeExpiry(LocalDate expiresAt, Long id) {
        return encode(new Payload(SortMode.EXPIRY_ASC.name(), ISO_DATE.format(expiresAt), id));
    }
    public static String encodePrice(int price, Long id) {
        return encode(new Payload(SortMode.PRICE_ASC.name(), Integer.toString(price), id));
    }

    private static String encode(Payload p){
        String raw = String.join("|", p.mode(), p.k1(), String.valueOf(p.k2()));
        return ENC.encodeToString(raw.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
    public static Payload decodeOrNull(String token){
        if (token == null || token.isBlank()) return null;
        try {
            String raw = new String(DEC.decode(token), java.nio.charset.StandardCharsets.UTF_8);
            String[] parts = raw.split("\\|", 3);
            if (parts.length != 3) return null;
            // validate mode
            SortMode.valueOf(parts[0]);
            Long id = Long.parseLong(parts[2]);
            return new Payload(parts[0], parts[1], id);
        } catch (Exception ignore) {
            return null;
        }
    }
}