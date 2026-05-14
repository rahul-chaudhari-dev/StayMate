package com.java.example.StayMate.dto;

import com.java.example.StayMate.entity.HotelContactInfo;
import lombok.Data;


@Data
public class HotelDto {
    private Long id;

    private String name;

    private String city;

    private String[] photos;

    private String[] amenities;

    private HotelContactInfo contactInfo;

    private boolean active;
}
