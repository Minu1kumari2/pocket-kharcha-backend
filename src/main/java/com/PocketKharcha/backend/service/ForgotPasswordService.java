package com.PocketKharcha.backend.service;

import com.PocketKharcha.backend.model.PasswordResetOtp;
import com.PocketKharcha.backend.model.User;
import com.PocketKharcha.backend.repository.PasswordResetOtpRepository;
import com.PocketKharcha.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
public class ForgotPasswordService {

    @Autowired
    private PasswordResetOtpRepository otpRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Transactional
    public void generateAndSendOtp(String email) {
        // Verify user exists first
        userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("No account found with this email"));

        // Generate secure 6-digit OTP
        String otp = String.valueOf(new SecureRandom().nextInt(900000) + 100000);

        // Remove any old OTPs for this email
        otpRepository.deleteByEmail(email);

        // Save new OTP with 10 min expiry
        PasswordResetOtp entity = new PasswordResetOtp();
        entity.setEmail(email);
        entity.setOtp(otp);
        entity.setExpiresAt(LocalDateTime.now().plusMinutes(10));
        entity.setUsed(false);
        otpRepository.save(entity);

        // Send email
        emailService.sendOtp(email, otp);
    }

    @Transactional
    public void resetPassword(String email, String otp, String newPassword) {
        // Find matching unused OTP
        PasswordResetOtp record = otpRepository
            .findByEmailAndOtpAndUsedFalse(email, otp)
            .orElseThrow(() -> new RuntimeException("Invalid OTP. Please check and try again."));

        // Check not expired
        if (record.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("OTP has expired. Please request a new one.");
        }

        // Update user password
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        // Mark OTP as used (can't reuse it)
        record.setUsed(true);
        otpRepository.save(record);
    }
}