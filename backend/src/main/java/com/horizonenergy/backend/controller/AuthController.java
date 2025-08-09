package com.horizonenergy.backend.controller;

import com.horizonenergy.backend.model.EmailVerificationToken;
import com.horizonenergy.backend.model.EmailVerificationTokenRepository;
import com.horizonenergy.backend.model.User;
import com.horizonenergy.backend.service.EmailService;
import com.horizonenergy.backend.service.UserService;
import com.horizonenergy.backend.service.VerificationEmailTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private UserService userService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private EmailVerificationTokenRepository emailVerificationTokenRepository;

    @Value("${app.frontend.base-url:http://localhost:5173}")
    private String frontendBaseUrl;

    @Value("${app.email.verification.enabled:true}")
    private boolean emailVerificationEnabled;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        try {
            // Check if user already exists
            User existingUser = userService.findByEmail(user.getEmail());
            if (existingUser != null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "User with this email already exists");
                return ResponseEntity.badRequest().body(error);
            }

            // Register user and generate verification token
            String token = userService.registerUserWithVerification(user);
            String verificationLink = frontendBaseUrl + "/verify-email?token=" + token;
            
            if (emailVerificationEnabled) {
                try {
                    emailService.sendVerificationEmail(user.getEmail(), verificationLink);
                } catch (Exception emailException) {
                    // In development, don't delete the user - just log the error
                    logger.warn("Email sending failed for user {}: {}. User registration will still succeed.", 
                               user.getEmail(), emailException.getMessage());
                    // Don't delete user in development - allow registration to succeed
                }
            } else {
                // For development, auto-verify the email
                user.setEmailVerified(true);
                userService.saveUser(user);
            }

            Map<String, Object> response = new HashMap<>();
            if (emailVerificationEnabled) {
                response.put("message", "User registered successfully! Please check your email to verify your account.");
                response.put("emailSent", "true");
                // In development, also return the verification link for testing
                response.put("verificationLink", verificationLink);
            } else {
                response.put("message", "User registered successfully! Email verification is disabled in development.");
                response.put("emailSent", false);
            }
            // Don't return user data for security reasons
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Registration failed: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/test")
    public ResponseEntity<Map<String, String>> test() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Auth API is working!");
        response.put("status", "success");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(@RequestParam("token") String token) {
        logger.info("Verification attempt for token: {}", token);
        
        EmailVerificationToken verificationToken = emailVerificationTokenRepository.findByToken(token).orElse(null);
        if (verificationToken == null) {
            logger.warn("Invalid or expired token: {}", token);
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid or expired verification token."));
        }
        if (verificationToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            logger.warn("Expired token: {}", token);
            emailVerificationTokenRepository.delete(verificationToken);
            return ResponseEntity.badRequest().body(Map.of("error", "Verification token has expired."));
        }
        
        User user = verificationToken.getUser();
        user.setEmailVerified(true);
        userService.saveUser(user);
        emailVerificationTokenRepository.delete(verificationToken);
        
        logger.info("Email verified successfully for user: {}", user.getEmail());
        return ResponseEntity.ok(Map.of("message", "Email verified successfully."));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginRequest) {
        try {
            String email = loginRequest.get("email");
            String password = loginRequest.get("password");
            
            User user = userService.findByEmail(email);
            if (user != null && userService.validatePassword(password, user.getPassword())) {
                // Only check email verification if it's enabled
                if (emailVerificationEnabled && !user.isEmailVerified()) {
                    Map<String, String> error = new HashMap<>();
                    error.put("error", "Email not verified. Please check your email for the verification link.");
                    return ResponseEntity.status(403).body(error);
                }
                Map<String, Object> response = new HashMap<>();
                response.put("message", "Login successful");
                response.put("user", user);
                return ResponseEntity.ok(response);
            } else {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Invalid email or password");
                return ResponseEntity.badRequest().body(error);
            }
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Login failed: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<?> resendVerification(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        User user = userService.findByEmail(email);
        
        // Always return the same response to avoid revealing registration status
        String genericMsg = "If your email is registered and not yet verified, you will receive a verification email.";
        
        if (user == null || user.isEmailVerified()) {
            return ResponseEntity.ok(Map.of("message", genericMsg));
        }
        
        try {
            // Generate new token and send email
            String token = userService.registerUserWithVerification(user);
            String verificationLink = frontendBaseUrl + "/verify-email?token=" + token;
            emailService.sendVerificationEmail(user.getEmail(), verificationLink);
            return ResponseEntity.ok(Map.of("message", genericMsg));
        } catch (Exception e) {
            logger.error("Failed to resend verification email: {}", e.getMessage());
            return ResponseEntity.ok(Map.of("message", genericMsg));
        }
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> request) {
        logger.info("Forgot password request received: {}", request);
        try {
            String email = request.get("email");
            if (email == null || email.trim().isEmpty()) {
                logger.warn("Email is null or empty in forgot password request");
                Map<String, String> error = new HashMap<>();
                error.put("error", "Email is required");
                return ResponseEntity.badRequest().body(error);
            }

            logger.info("Looking up user with email: {}", email);
            User user = userService.findByEmail(email);
            if (user == null) {
                logger.info("Password reset requested for non-existent email: {}", email);
                // Don't reveal if user exists or not for security
                Map<String, String> response = new HashMap<>();
                response.put("message", "If an account with this email exists, a password reset link has been sent");
                logger.info("Returning response for non-existent user: {}", response);
                return ResponseEntity.ok(response);
            }

            logger.info("Password reset requested for user: {} (email verified: {})", email, user.isEmailVerified());

            // Generate password reset token
            String token = userService.createPasswordResetToken(email);
            String resetLink = frontendBaseUrl + "/reset-password?token=" + token;
            logger.info("Generated reset link: {}", resetLink);

            try {
                emailService.sendPasswordResetEmail(email, resetLink, user.getFirstName());
                logger.info("Password reset email sent successfully to: {}", email);
                Map<String, Object> response = new HashMap<>();
                response.put("message", "If an account with this email exists, a password reset link has been sent");
                response.put("emailSent", true);
                // In development, also return the reset link for testing
                response.put("resetLink", resetLink);
                logger.info("Returning success response: {}", response);
                return ResponseEntity.ok(response);
            } catch (Exception emailException) {
                logger.warn("Email sending failed for password reset to {}: {}", email, emailException.getMessage());
                Map<String, String> error = new HashMap<>();
                error.put("error", "Failed to send password reset email");
                return ResponseEntity.badRequest().body(error);
            }
        } catch (Exception e) {
            logger.error("Exception in forgot password: ", e);
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to process password reset request: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request) {
        try {
            String token = request.get("token");
            String newPassword = request.get("newPassword");

            if (token == null || token.trim().isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Reset token is required");
                return ResponseEntity.badRequest().body(error);
            }

            if (newPassword == null || newPassword.trim().isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "New password is required");
                return ResponseEntity.badRequest().body(error);
            }

            if (newPassword.length() < 6) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Password must be at least 6 characters long");
                return ResponseEntity.badRequest().body(error);
            }

            // Reset password
            User user = userService.resetPassword(token, newPassword);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Password reset successfully");
            response.put("email", user.getEmail());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to reset password: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/validate-reset-token")
    public ResponseEntity<?> validateResetToken(@RequestParam("token") String token) {
        try {
            boolean isValid = userService.isValidPasswordResetToken(token);
            Map<String, Object> response = new HashMap<>();
            response.put("valid", isValid);
            if (isValid) {
                response.put("message", "Reset token is valid");
            } else {
                response.put("message", "Invalid or expired reset token");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to validate reset token: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
} 