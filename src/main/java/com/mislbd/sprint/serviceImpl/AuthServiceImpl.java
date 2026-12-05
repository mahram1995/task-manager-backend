package com.mislbd.sprint.serviceImpl;

import com.mislbd.sprint.dto.UserDomain;
import com.mislbd.sprint.entity.Enums;
import com.mislbd.sprint.entity.PasswordResetTokenEntity;
import com.mislbd.sprint.entity.UserEntity;
import com.mislbd.sprint.mapper.UserMapper;
import com.mislbd.sprint.repository.PasswordResetTokenRepository;
import com.mislbd.sprint.repository.UserRepository;
import com.mislbd.sprint.security.JwtService;
import com.mislbd.sprint.dto.ApiDtos;
import com.mislbd.sprint.exception.UserPhotoValidationException;
import com.mislbd.sprint.service.AuthService;
import com.mislbd.sprint.specification.UserSpecification;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.security.authentication.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;

@Component
public class AuthServiceImpl implements AuthService {
    public final UserRepository userRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final AuthenticationManager manager;
    private final JwtService jwt;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;
    private final String frontendUrl;
    private final String mailFrom;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final long MIN_IMAGE_SIZE = 100 * 1024; // 100 KB
    private static final long MAX_IMAGE_SIZE = 300 * 1024; // 300 KB



    public AuthServiceImpl(
            UserRepository userRepository,
            PasswordResetTokenRepository passwordResetTokenRepository,
            AuthenticationManager m,
            JwtService j,
            PasswordEncoder passwordEncoder,
            JavaMailSender mailSender,
            @Value("${app.frontend-url:http://localhost:4200}") String frontendUrl,
            @Value("${app.mail.from:no-reply@localhost}") String mailFrom) {
        this.userRepository = userRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        manager = m;
        jwt = j;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
        this.frontendUrl = frontendUrl;
        this.mailFrom = mailFrom;
    }

    @Override
    public ApiDtos.LoginResponse login(ApiDtos.LoginRequest r) {
        manager.authenticate(new UsernamePasswordAuthenticationToken(r.userName(), r.password()));
        UserEntity user = userRepository.findByUserName(r.userName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if(!user.isActive()){
            throw new AccessDeniedException("User is Inactive");
        }
        return new ApiDtos.LoginResponse(
                jwt.generate(r.userName()),
                r.userName(),
                user.isPasswordResetRequired()
        );
    }

    @Override
    public String register(UserDomain request) {
        validateUserPhoto(request.getUserPhoto());
        if (userRepository.existsByUserName(request.getUserName())) {
            throw new IllegalArgumentException("Username already exists");
        }

        UserEntity user = UserMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setActive(true);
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
        user.setPasswordResetRequired(existingUser.isPasswordResetRequired());
        user.setPasswordResetReason(existingUser.getPasswordResetReason());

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
    public UserDomain setUserActive(Long userId, boolean active, String requesterUserName) {
        UserEntity user = requireOwnUser(userId, requesterUserName);
        user.setActive(active);
        UserDomain response = UserMapper.toDTO(userRepository.save(user));
        response.setPassword(null);
        return response;
    }

    @Override
    public void setTemporaryPassword(Long userId, String temporaryPassword, String reason) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setPassword(passwordEncoder.encode(temporaryPassword));
        user.setPasswordResetRequired(true);
        user.setPasswordResetReason(reason.trim());
        userRepository.save(user);
    }

    @Override
    public void changeTemporaryPassword(String userName, String newPassword) {
        UserEntity user = userRepository.findByUserName(userName)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (!user.isPasswordResetRequired()) {
            throw new IllegalArgumentException("A password change is not required for this account");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordResetRequired(false);
        user.setPasswordResetReason(null);
        userRepository.save(user);
    }

    @Override
    public void sendPasswordResetLink(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new IllegalArgumentException("User does not have an email address");
        }

        byte[] tokenBytes = new byte[32];
        SECURE_RANDOM.nextBytes(tokenBytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);

        passwordResetTokenRepository.deleteByUserId(userId);
        PasswordResetTokenEntity resetToken = new PasswordResetTokenEntity();
        resetToken.setTokenHash(hashToken(token));
        resetToken.setUserId(userId);
        resetToken.setExpiresAt(LocalDateTime.now().plusMinutes(20));
        passwordResetTokenRepository.save(resetToken);

        String resetUrl = frontendUrl.replaceAll("/+$", "")
                + "/login/reset-password/" + token;
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailFrom);
        message.setTo(user.getEmail());
        message.setSubject("Reset your password");
        message.setText("Use this link to reset your password. It expires in 20 minutes:\n\n" + resetUrl);
        mailSender.send(message);
    }

    private UserEntity requireOwnUser(Long userId, String requesterUserName) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        UserEntity requester = userRepository.findByUserName(requesterUserName)
                .orElseThrow(() -> new AccessDeniedException("Authenticated user not found"));
        if (requester.getCategory() != Enums.UserCategory.SCRUM_MASTER) {
            throw new AccessDeniedException("Only Scrum Masters can change account status");
        }

        if (user.getUserName().equals(requesterUserName)) {
            throw new AccessDeniedException("You can't change your status");
        }
        return user;
    }

    @Override
    public void resetPassword(String token, String password) {
        PasswordResetTokenEntity resetToken = passwordResetTokenRepository.findById(hashToken(token))
                .orElseThrow(() -> new IllegalArgumentException("Password reset link is invalid or expired"));
        if (resetToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            passwordResetTokenRepository.delete(resetToken);
            throw new IllegalArgumentException("Password reset link is invalid or expired");
        }

        UserEntity user = userRepository.findById(resetToken.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setPassword(passwordEncoder.encode(password));
        user.setPasswordResetRequired(false);
        user.setPasswordResetReason(null);
        userRepository.save(user);
        passwordResetTokenRepository.delete(resetToken);
    }

    private String hashToken(String token) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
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
