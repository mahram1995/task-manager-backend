package com.mislbd.sprint.controller;

import com.mislbd.sprint.security.JwtService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import lombok.RequiredArgsConstructor;

import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class SwaggerAuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Operation(
            summary = "Swagger Developer Login",
            description = "Generate a JWT using username and password",
            security = {}
    )
    @PostMapping(
            value = "/swagger-token",
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public Map<String, Object> generateToken(
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            @RequestParam("grant_type") String grantType,
            @RequestParam(value = "scope", defaultValue = "api") String scope) {

        if (!"password".equals(grantType)) {
            throw new IllegalArgumentException("Unsupported grant type");
        }

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        String token = jwtService.generate(userDetails.getUsername());

        return Map.of(
                "access_token", token,
                "token_type", "bearer",
                "expires_in", 28800,
                "scope", scope
        );
    }
}
