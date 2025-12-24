package com.webdev.connect.Controlers;

import com.webdev.connect.dto.LoginRequest;
import com.webdev.connect.dto.RegistrationRequest;
import com.webdev.connect.entity.User;
import com.webdev.connect.responses.LoginResponse;
import com.webdev.connect.repository.UserRepository;
import com.webdev.connect.services.AuthenticationService;
import com.webdev.connect.services.JwtService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Endpoints for user authentication and token management")
public class UserServices {

    private static final Logger logger = LoggerFactory.getLogger(UserServices.class);

    private final JwtService jwtService;
    private final AuthenticationService authenticationService;
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServices(
            JwtService jwtService,
            AuthenticationService authenticationService,
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.jwtService = jwtService;
        this.authenticationService = authenticationService;
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ---------------------------------------------------------
    // GET /me
    // ---------------------------------------------------------
    @Operation(
            summary = "Get authenticated user info",
            description = "Returns basic information for the currently authenticated user."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User info retrieved"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping("/me")
    @PreAuthorize("hasRole('USER')")
    public String getAllItems() {
        return "List of all items (GET request)";
    }

    // ---------------------------------------------------------
    // POST /signup
    // ---------------------------------------------------------
    @Operation(
            summary = "Register a new user",
            description = "Creates a new user account and returns the created user object."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User registered successfully",
                    content = @Content(schema = @Schema(implementation = User.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    @PostMapping("/signup")
    public ResponseEntity<User> register(
            @RequestBody RegistrationRequest registerUserDto
    ) {
        User registeredUser = authenticationService.signup(registerUserDto);
        return ResponseEntity.ok(registeredUser);
    }

    // ---------------------------------------------------------
    // POST /registration (manual)
    // ---------------------------------------------------------
    @Operation(
            summary = "Manual user registration",
            description = "Registers a user manually without authentication service. For testing only."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User created"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    @PostMapping("/registration")
    public String registration(@RequestBody RegistrationRequest registrationRequest) {
        User user = new User();
        user.setRealUsername(registrationRequest.getUsername());
        user.setEmail(registrationRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registrationRequest.getPassword()));
        user.setRole("ROLE_USER");
        user.setEnabled(true);

        userRepository.save(user);
        return "Created item with details: " + user.toString();
    }

    // ---------------------------------------------------------
    // POST /login
    // ---------------------------------------------------------
    @Operation(
            summary = "User login",
            description = "Authenticates user and returns JWT access token."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login successful",
                    content = @Content(schema = @Schema(implementation = LoginResponse.class))),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest loginRequest
    ) {
        logger.info("Login endpoint reached for email: {}", loginRequest.getEmail());

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );

        if (!authentication.isAuthenticated()) {
            throw new UsernameNotFoundException("Invalid credentials");
        }

        String jwtToken = jwtService.generateAccessToken(loginRequest.getEmail());

        LoginResponse loginResponse = new LoginResponse()
                .setToken(jwtToken)
                .setExpiresIn(jwtService.getExpirationTime());

        logger.info("Login successful for {}", loginRequest.getEmail());
        return ResponseEntity.ok(loginResponse);
    }

    // ---------------------------------------------------------
    // POST /refresh
    // ---------------------------------------------------------
    @Operation(
            summary = "Refresh access token",
            description = "Generates a new access token using a valid refresh token stored in cookies."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Token refreshed"),
            @ApiResponse(responseCode = "401", description = "Invalid or expired refresh token")
    })
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(
            @Parameter(description = "Refresh token stored in cookie")
            @CookieValue("refresh_token") String refreshToken
    ) {
        String userEmail = jwtService.extractUsername(refreshToken);

        if (!jwtService.isTokenValid(refreshToken, userEmail)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String newAccessToken = jwtService.generateAccessToken(userEmail);

        return ResponseEntity.ok(Map.of("access_token", newAccessToken));
    }

    // ---------------------------------------------------------
    // POST /logout
    // ---------------------------------------------------------
    @Operation(
            summary = "Logout user",
            description = "Clears refresh token cookie and logs out the user."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Logged out successfully")
    })
    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        ResponseCookie deleteCookie = ResponseCookie.from("refresh_token", "")
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .path("api/auth/refresh")
                .maxAge(0)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, deleteCookie.toString())
                .body("Logged out");
    }
}