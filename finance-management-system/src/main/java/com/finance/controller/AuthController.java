package com.finance.controller;

import com.finance.dto.ApiResponse;
import com.finance.dto.AuthRequest;
import com.finance.dto.AuthResponse;
import com.finance.dto.RegisterRequest;
import com.finance.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication APIs", description = "Endpoints for user registration and authentication handling")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Register user", description = "Register a new user in the system with roles like ADMIN, ANALYST, or VIEWER.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(schema = @Schema(implementation = RegisterRequest.class), examples = @ExampleObject(value = "{\n  \"username\": \"johndoe\",\n  \"email\": \"john@example.com\",\n  \"password\": \"securePass123\",\n  \"role\": \"VIEWER\"\n}")))
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Operation successful", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\n  \"status\": \"success\",\n  \"message\": \"User successfully registered\",\n  \"data\": null\n}"))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Error occurred", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\n  \"status\": \"error\",\n  \"message\": \"Operation failed\",\n  \"errors\": \"Username is already taken!\"\n}")))
    })
    public ResponseEntity<ApiResponse<String>> register(@Valid @RequestBody RegisterRequest request) {
        log.info("Received request to register user: {}", request.getUsername());
        authService.register(request);
        return new ResponseEntity<>(ApiResponse.success("User successfully registered", null), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate user", description = "Authenticate a user with username and password to generate a stateless JWT token.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(schema = @Schema(implementation = AuthRequest.class), examples = @ExampleObject(value = "{\n  \"username\": \"johndoe\",\n  \"password\": \"securePass123\"\n}")))
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\n  \"status\": \"success\",\n  \"message\": \"Authentication successful\",\n  \"data\": {\n    \"token\": \"eyJhbGciOiJIUzI1...\",\n    \"username\": \"johndoe\",\n    \"role\": \"VIEWER\"\n  }\n}"))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Error occurred", content = @Content(mediaType = "application/json", examples = @ExampleObject(value = "{\n  \"status\": \"error\",\n  \"message\": \"Unauthorized access. Please provide a valid token.\",\n  \"errors\": \"Bad credentials\"\n}")))
    })
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody AuthRequest request) {
        log.info("Received login request for user: {}", request.getUsername());
        AuthResponse token = authService.authenticate(request);
        return ResponseEntity.ok(ApiResponse.success("Authentication successful", token));
    }
}
