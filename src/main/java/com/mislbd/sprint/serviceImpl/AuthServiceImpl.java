package com.mislbd.sprint.serviceImpl;

import com.mislbd.sprint.dto.UserDomain;
import com.mislbd.sprint.entity.UserEntity;
import com.mislbd.sprint.mapper.UserMapper;
import com.mislbd.sprint.repository.UserRepository;
import com.mislbd.sprint.security.JwtService;
import com.mislbd.sprint.dto.ApiDtos;
import com.mislbd.sprint.exception.UserPhotoValidationException;
import com.mislbd.sprint.service.AuthService;
import com.mislbd.sprint.specification.UserSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.security.authentication.*;

import java.util.List;

@Component
public class AuthServiceImpl implements AuthService {
    public final UserRepository userRepository;
    private final AuthenticationManager manager;
    private final JwtService jwt;
    private final PasswordEncoder passwordEncoder;
    private static final long MIN_IMAGE_SIZE = 100 * 1024; // 100 KB
    private static final long MAX_IMAGE_SIZE = 300 * 1024; // 300 KB



    public AuthServiceImpl(UserRepository userRepository, AuthenticationManager m, JwtService j, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        manager = m;
        jwt = j;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public ApiDtos.LoginResponse login(ApiDtos.LoginRequest r) {
        manager.authenticate(new UsernamePasswordAuthenticationToken(r.userName(), r.password()));
        return new ApiDtos.LoginResponse(jwt.generate(r.userName()), r.userName());
    }

    @Override
    public String register(UserDomain request) {
        validateUserPhoto(request.getUserPhoto());
        if (userRepository.existsByUserName(request.getUserName())) {
            throw new IllegalArgumentException("Username already exists");
        }

        UserEntity user = UserMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        userRepository.save(user);

        return "User registered successfully";
    }

    @Override
    public String update(UserDomain request) {
        validateUserPhoto(request.getUserPhoto());

        UserEntity existingUser = userRepository.findByUserName(request.getUserName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        UserEntity user = UserMapper.toEntity(request);
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            user.setPassword(existingUser.getPassword());
        } else {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        userRepository.save(user);
        return "User updated successfully";
    }

    @Override
    public UserDomain getUserById(Long userId) {
        UserDomain user = userRepository.findById(userId)
                .map(UserMapper::toDTO)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setPassword(null);
        return user;
    }

    @Override
    public byte[] getImageByUserName(String userName) {

        UserEntity user = userRepository.findByUserName(userName)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getUserPhoto() == null || user.getUserPhoto().length == 0) {
            throw new RuntimeException("User image not found");
        }

        return user.getUserPhoto();
    }


    @Override
    public List<UserDomain> getUsers(
            String userName,
            String mobileNumber,
            String email) {

        return userRepository.findAll(
                        UserSpecification.search(userName, mobileNumber, email)
                )
                .stream()
                .map(UserMapper::toDTO)
                .toList();
    }


    @Override
    public Page<UserDomain> getUsers(
            String userName,
            String mobileNumber,
            String email,
            Pageable pageable) {

        return userRepository.findAll(
                UserSpecification.search(userName, mobileNumber, email),
                pageable
        ).map(UserMapper::toDTO);
    }

    private void validateUserPhoto(byte[] userPhoto) {

        if (userPhoto == null || userPhoto.length == 0) {
            throw new UserPhotoValidationException("User photo is required");
        }

        if (userPhoto.length < MIN_IMAGE_SIZE) {
            throw new UserPhotoValidationException(
                    "User photo size must be at least 100 KB"
            );
        }

        if (userPhoto.length > MAX_IMAGE_SIZE) {
            throw new UserPhotoValidationException(
                    "User photo size must not exceed 300 KB"
            );
        }
    }


}
