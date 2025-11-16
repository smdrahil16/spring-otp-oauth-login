package com.example.oauth_demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpService {

    private static class OtpData {
        private final String code;
        private final Instant expiresAt;

        public OtpData(String code, Instant expiresAt) {
            this.code = code;
            this.expiresAt = expiresAt;
        }

        public String getCode() {
            return code;
        }

        public Instant getExpiresAt() {
            return expiresAt;
        }
    }

    // email -> otp data
    private final Map<String, OtpData> otpStore = new ConcurrentHashMap<>();

    private final SecureRandom random = new SecureRandom();

    // 5 days
    private static final long OTP_EXPIRY_SECONDS =  5 * 24 * 60 * 60 ;

    @Autowired
    private EmailService emailService;

    // Generate 6-digit OTP
    private String generateOtp() {
        int otp = 100000 + random.nextInt(900000); // 100000–999999
        return String.valueOf(otp);
    }

    public boolean createAndSendOtp(String email) {
        String otp = generateOtp();
        Instant expiresAt = Instant.now().plusSeconds(OTP_EXPIRY_SECONDS);

        otpStore.put(email, new OtpData(otp, expiresAt));

        String subject = "Your Login OTP";
        String message = "<h3>Your OTP is: <b>" + otp + "</b></h3>" +
                "<p>This OTP is valid for 5 days.</p>";

        return emailService.sendEmail(subject, message, email);
    }

    public boolean validateOtp(String email, String otp) {
        OtpData data = otpStore.get(email);
        if (data == null) {
            return false;
        }

        // expired?
        if (data.getExpiresAt().isBefore(Instant.now())) {
            otpStore.remove(email);
            return false;
        }

        boolean match = data.getCode().equals(otp);
        if (match) {
            // remove after successful use
            otpStore.remove(email);
        }
        return match;
    }
}
