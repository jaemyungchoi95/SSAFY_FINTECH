package com.ssafy.fintech.gifthub.gifticon.controller;

import com.ssafy.fintech.gifthub.global.util.Base64Encoder;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/gifticons")
public class GifticonController {

    @PostMapping
    public String registerGifticon(@RequestPart("file") MultipartFile file) throws IOException {
        String encodedImage = Base64Encoder.encode(file);

        return encodedImage;
    }
}
