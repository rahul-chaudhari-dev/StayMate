package com.java.example.StayMate.dto;

import com.java.example.StayMate.entity.User;
import com.java.example.StayMate.entity.enums.Gender;
import jakarta.persistence.*;

public class GuestDto {

    private Long id;

    private User user;

    private String name;

    private Gender gender;

    private Integer age;

}
