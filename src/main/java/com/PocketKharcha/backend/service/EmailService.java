package com.PocketKharcha.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public void sendOtp(String toEmail, String otp) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("Pocket Kharcha – Password Reset OTP");
        message.setText(
            "Hello,\n\n" +
            "Your OTP for resetting your Pocket Kharcha password is:\n\n" +
            "  " + otp + "\n\n" +
            "This OTP is valid for 10 minutes only.\n" +
            "If you did not request this, please ignore this email.\n\n" +
            "– Pocket Kharcha Team"
        );
        mailSender.send(message);
    }
}