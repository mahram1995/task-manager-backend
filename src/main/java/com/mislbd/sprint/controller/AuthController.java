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
            @PathVariable Long userId) {
        return ResponseEntity.ok(authService.getUserById(userId));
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