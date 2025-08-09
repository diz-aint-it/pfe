package com.horizonenergy.backend.service;

import com.horizonenergy.backend.model.User;
import com.horizonenergy.backend.model.UserRepository;
import com.horizonenergy.backend.model.EmailVerificationToken;
import com.horizonenergy.backend.model.EmailVerificationTokenRepository;
import com.horizonenergy.backend.model.PasswordResetToken;
import com.horizonenergy.backend.model.PasswordResetTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.security.SecureRandom;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailVerificationTokenRepository emailVerificationTokenRepository;

    @Autowired
    private PasswordResetTokenRepository passwordResetTokenRepository;

    public User registerUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    @Transactional
    public String registerUserWithVerification(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setEmailVerified(false);
        User savedUser = userRepository.save(user);

        // Generate secure random token
        SecureRandom random = new SecureRandom();
        String token = new BigInteger(130, random).toString(32);
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(1);

        // Remove any existing token for this user
        emailVerificationTokenRepository.deleteByUser(savedUser);

        // Store token
        EmailVerificationToken verificationToken = new EmailVerificationToken();
        verificationToken.setToken(token);
        verificationToken.setUser(savedUser);
        verificationToken.setExpiresAt(expiresAt);
        emailVerificationTokenRepository.save(verificationToken);

        return token;
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public boolean validatePassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    public User saveUser(User user) {
        return userRepository.save(user);
    }

    @Transactional
    public void deleteUser(Long userId) {
        // First delete any verification tokens for this user
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            emailVerificationTokenRepository.deleteByUser(user);
            passwordResetTokenRepository.deleteByUser(user);
        }
        // Then delete the user
        userRepository.deleteById(userId);
    }

    @Transactional
    public String createPasswordResetToken(String email) {
        User user = findByEmail(email);
        if (user == null) {
            throw new RuntimeException("User not found with email: " + email);
        }

        // Generate secure random token
        SecureRandom random = new SecureRandom();
        String token = new BigInteger(130, random).toString(32);
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(1);

        // Remove any existing tokens for this user
        passwordResetTokenRepository.deleteByUser(user);

        // Store new token
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setToken(token);
        resetToken.setUser(user);
        resetToken.setExpiresAt(expiresAt);
        resetToken.setUsed(false);
        passwordResetTokenRepository.save(resetToken);

        return token;
    }

    @Transactional
    public User resetPassword(String token, String newPassword) {
        PasswordResetToken resetToken = passwordResetTokenRepository.findByTokenAndUsedFalse(token)
                .orElseThrow(() -> new RuntimeException("Invalid or expired reset token"));

        if (resetToken.isExpired()) {
            throw new RuntimeException("Reset token has expired");
        }

        // Update user password
        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        user = userRepository.save(user);

        // Mark token as used
        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);

        return user;
    }

    public boolean isValidPasswordResetToken(String token) {
        return passwordResetTokenRepository.findByTokenAndUsedFalse(token)
                .map(tokenEntity -> !tokenEntity.isExpired())
                .orElse(false);
    }

    public Page<User> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User updateUser(Long id, User updatedUser) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            User existingUser = userOpt.get();
            
            // Update fields
            if (updatedUser.getFirstName() != null) {
                existingUser.setFirstName(updatedUser.getFirstName());
            }
            if (updatedUser.getLastName() != null) {
                existingUser.setLastName(updatedUser.getLastName());
            }
            if (updatedUser.getEmail() != null) {
                existingUser.setEmail(updatedUser.getEmail());
            }
            if (updatedUser.getCompanyName() != null) {
                existingUser.setCompanyName(updatedUser.getCompanyName());
            }
            if (updatedUser.getRole() != null) {
                existingUser.setRole(updatedUser.getRole());
            }
            
            return userRepository.save(existingUser);
        }
        throw new RuntimeException("User not found with id: " + id);
    }
} 