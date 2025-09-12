package com.ssafy.fintech.gifthub.global.util;

import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;

public abstract class Base64Encoder {

    @NotNull
    public static String encode(MultipartFile file) throws IOException {
        byte[] fileBytes = file.getBytes();
        String base64String = Base64.getEncoder().encodeToString(fileBytes);
        String mimeType = file.getContentType();
        if (mimeType != null) {
            return "data:" + mimeType + ";base64," + base64String;
        }
        return base64String;
    }
}
