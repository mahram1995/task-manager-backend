package com.mislbd.sprint.controller;

import com.mislbd.sprint.dto.UserDomain;
import com.mislbd.sprint.service.AuthService;
import com.mislbd.sprint.dto.ApiDtos;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // this is for login from swagger API UI
    @Operation(
            summary = "User Login",
            security = {}
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Login successful"),
            @ApiResponse(responseCode = "401",
                    description = "Invalid username or password")
    })
    @PostMapping("/login")
    public ApiDtos.LoginResponse login(@Valid @RequestBody ApiDtos.LoginRequest r) {
        System.out.println("hello login");
        return authService.login(r);
    }

    @PostMapping("/create")
    public ResponseEntity<UserDomain> create(
            @RequestBody UserDomain request) {

        authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(request);
    }

    @PostMapping("/update")
    public ResponseEntity<UserDomain> update(
            @RequestBody UserDomain request) {

        authService.update(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(request);
    }

    @GetMapping("/get-image/{userName}")
    public ResponseEntity<byte[]> getImageByUserName(
            @PathVariable(name = "userName") String userName) {

        byte[] image = authService.getImageByUserName(userName);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(image);
    }

    @GetMapping("/get-user/{userId}")
    public ResponseEntity<UserDomain> getUserById(
            @PathVariable(name="userId") Long userId) {
        return ResponseEntity.ok(authService.getUserById(userId));
    }

    @PutMapping("/get-user/{userId}/active")
    public ResponseEntity<UserDomain> setUserActive(
            @PathVariable(name = "userId") Long userId,
            @RequestBody ApiDtos.UserStatusRequest request,
            Principal principal) {
        return ResponseEntity.ok(
                authService.setUserActive(userId, request.active(), principal.getName())
        );
    }

    @PostMapping("/password-reset-link/{userId}")
    public ResponseEntity<Void> sendPasswordResetLink(
            @PathVariable(name = "userId") Long userId) {
        authService.sendPasswordResetLink(userId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/get-user/{userId}/temporary-password")
    public ResponseEntity<Void> setTemporaryPassword(
            @PathVariable(name = "userId") Long userId,
            @Valid @RequestBody ApiDtos.TemporaryPasswordRequest request) {
        authService.setTemporaryPassword(
                userId,
                request.temporaryPassword(),
                request.reason()
        );
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/change-temporary-password")
    public ResponseEntity<Void> changeTemporaryPassword(
            @Valid @RequestBody ApiDtos.ChangeTemporaryPasswordRequest request,
            Principal principal) {
        authService.changeTemporaryPassword(principal.getName(), request.password());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/password-reset")
    public ResponseEntity<Void> resetPassword(
            @Valid @RequestBody ApiDtos.PasswordResetRequest request) {
        authService.resetPassword(request.token(), request.password());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/get-user")
    public ResponseEntity<?> getUsers(

            @RequestParam(name = "userName", required = false) String userName,
            @RequestParam(name = "mobileNumber",required = false) String mobileNumber,
            @RequestParam(name = "email",required = false) String email,

            @RequestParam(name = "page",required = false) Integer page,
            @RequestParam(name = "size",required = false) Integer size,
            @RequestParam(name = "asList", required = false, defaultValue = "true")
            boolean asList
    ) {

        // Pagination requested
        if (asList) {

            int pageNumber = page != null ? page : 0;
            int pageSize = size != null ? size : 10;

            if (pageNumber < 0 || pageSize < 1 || pageSize > 500) {
                return ResponseEntity.badRequest()
                        .body("Invalid pagination parameters");
            }

            Pageable pageable = PageRequest.of(
                    pageNumber,
                    pageSize,
                    Sort.by(Sort.Direction.DESC, "id")
            );

            return ResponseEntity.ok(
                    authService.getUsers(
                            userName,
                            mobileNumber,
                            email,
                            pageable
                    )
            );
        }

        // Return normal list
        return ResponseEntity.ok(
                authService.getUsers(userName, mobileNumber, email)
        );
    }

}