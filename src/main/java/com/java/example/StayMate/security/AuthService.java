package com.java.example.StayMate.security;

import com.java.example.StayMate.dto.LoginDto;
import com.java.example.StayMate.dto.SignUpRequestDto;
import com.java.example.StayMate.dto.UserDto;
import com.java.example.StayMate.entity.User;
import com.java.example.StayMate.entity.enums.Roles;
import com.java.example.StayMate.exception.ResourceNotFoundException;
import com.java.example.StayMate.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.management.relation.Role;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public UserDto signup(SignUpRequestDto signUpRequestDto) {

        Optional<User> existingUser =
                userRepository.findByEmail(signUpRequestDto.getEmail());

        if(existingUser.isPresent()) {
            throw new RuntimeException("User already exists");
        }

        User newUser = modelMapper.map(signUpRequestDto, User.class);

        newUser.setRoles(Set.of(Roles.GUEST));

        newUser.setPassword(
                passwordEncoder.encode(signUpRequestDto.getPassword())
        );

        User savedUser = userRepository.save(newUser);

        return modelMapper.map(savedUser, UserDto.class);
    }

    public String[] login(LoginDto loginDto)
    {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                loginDto.getEmail(), loginDto.getPassword()
        ));

        User user = (User) authentication.getPrincipal();

        System.out.println(user.getAuthorities());
        String accessToken =  jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return new String[] {accessToken, refreshToken};

    }

    public String refreshToken(String refreshToken){
        Long id = jwtService.getUserIdFromTheUser(refreshToken);

        User user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User Not Found"));
        return jwtService.generateAccessToken(user);

    }
}
