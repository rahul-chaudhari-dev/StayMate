package com.java.example.StayMate.service;

import com.java.example.StayMate.dto.ProfileUpdateRequestDto;
import com.java.example.StayMate.dto.UserDto;
import com.java.example.StayMate.entity.User;

public interface UserService {

    User getUserById(Long id);

    void updateProfile(ProfileUpdateRequestDto dto);

    UserDto getProfile();
}
