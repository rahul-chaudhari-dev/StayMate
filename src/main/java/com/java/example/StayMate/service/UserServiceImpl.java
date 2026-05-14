package com.java.example.StayMate.service;

import com.java.example.StayMate.dto.ProfileUpdateRequestDto;
import com.java.example.StayMate.dto.UserDto;
import com.java.example.StayMate.entity.User;
import com.java.example.StayMate.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import static com.java.example.StayMate.util.AppUtils.getCurrentUser;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService, UserDetailsService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id).orElseThrow();
    }

    @Override
    public void updateProfile(ProfileUpdateRequestDto dto) {
        User user = getCurrentUser();

        if(dto.getDateOfBirth() != null){
            user.setDateOfBirth(dto.getDateOfBirth());
        }
        if(dto.getGender() != null){
            user.setGender(dto.getGender());
        }
        if(dto.getName() != null){
            user.setName(dto.getName());
        }

        userRepository.save(user);



    }

    @Override
    public UserDto getProfile() {
        return modelMapper.map(getCurrentUser(), UserDto.class);

    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByEmail(username).orElse(null);
    }
}
