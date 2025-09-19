package com.ssafy.fintech.gifthub.menu.dto;

import lombok.Data;

@Data
public class CreateMenuRequestDto {
    private Long brand_id;
    private String s3_key;
    private String description;
    private String name;
    private String title;
    private int price;
}
