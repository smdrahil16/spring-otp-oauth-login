package com.example.oauth_demo.controller;

import com.example.oauth_demo.config.JwtUtil;
import com.example.oauth_demo.dto.OtpRequest;
import com.example.oauth_demo.dto.OtpVerifyRequest;
import com.example.oauth_demo.model.CustomerUserDetails;
import com.example.oauth_demo.model.User;
import com.example.oauth_demo.repository.UserRepository;
import com.example.oauth_demo.service.OtpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

//    @Autowired
//    private AuthenticationManager authenticationManager;

    @Autowired
    private OtpService otpService;

    @Autowired
    private JwtUtil jwtUtil;

//    @PostMapping("/signup")
//    public ResponseEntity<?> registerUser(@RequestBody User user){
//        Map<String, Object> response = new HashMap<>();
//
//        if (user.getEmail() == null ||
//                user.getPassword() == null) {
//            response.put("success", false);
//            response.put("message", "All fields are required");
//            return ResponseEntity.badRequest().body(response);
//        }
//
//        Optional<User> existingUser = userRepository.findByEmail(user.getEmail());
//        if(existingUser.isPresent()){
//            response.put("success", false);
//            response.put("message", "Email already exists");
//            return ResponseEntity.badRequest().body(response);
//
//        }
//
//        user.setPassword(passwordEncoder.encode(user.getPassword()));
//        userRepository.save(user);
//
//        String token = jwtUtil.generateToken(new com.example.oauth_demo.model.CustomerUserDetails(user));
//
//        response.put("success",true);
//        response.put("message", "User registered successfully");
//        response.put("token", token);
//        return ResponseEntity.status(201).body(response);
//    }

    @PostMapping("/login/request-otp")
    public ResponseEntity<?> requestOtp(@RequestBody OtpRequest otpRequest) {

        Map<String, Object> response = new HashMap<>();
        String email = otpRequest.getEmail();

        if (email == null || email.isBlank()) {
            response.put("success", false);
            response.put("message", "Email is required");
            return ResponseEntity.badRequest().body(response);
        }

        // Auto-create user if not exists
        User user = userRepository.findByEmail(email).orElseGet(() -> {
            User newUser = new User();
            newUser.setEmail(email);
            return userRepository.save(newUser);
        });

        // Send OTP
        boolean sent = otpService.createAndSendOtp(email);

        if (!sent) {
            response.put("success", false);
            response.put("message", "Failed to send OTP. Try again");
            return ResponseEntity.internalServerError().body(response);
        }

        response.put("success", true);
        response.put("message", "OTP sent");
        return ResponseEntity.ok(response);
    }


    // ---------- STEP 2: Verify OTP & Login ----------
    @PostMapping("/login/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody OtpVerifyRequest verifyRequest) {
        Map<String, Object> response = new HashMap<>();

        String email = verifyRequest.getEmail();
        String otp = verifyRequest.getOtp();

        if (email == null || otp == null || email.isBlank() || otp.isBlank()) {
            response.put("success", false);
            response.put("message", "Email and OTP are required");
            return ResponseEntity.badRequest().body(response);
        }

        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isEmpty()) {
            response.put("success", false);
            response.put("message", "No user found with this email");
            return ResponseEntity.badRequest().body(response);
        }

        boolean valid = otpService.validateOtp(email, otp);
        if (!valid) {
            response.put("success", false);
            response.put("message", "Invalid or expired OTP");
            return ResponseEntity.status(400).body(response);
        }

        User user = optionalUser.get();
        CustomerUserDetails userDetails = new CustomerUserDetails(user);
        String token = jwtUtil.generateToken(userDetails);

        response.put("success", true);
        response.put("token", token);
        response.put("message", "Login successful");
        return ResponseEntity.ok(response);
    }


//    @PostMapping("/login")
//    public ResponseEntity<?> loginUser(@RequestBody Map<String, String> loginData){
//        Map<String, String> response = new HashMap<>();
//
//        String email = loginData.get("email");
//        String password = loginData.get("password");
//
//        if (email == null || password == null) {
//            response.put("success", String.valueOf(false));
//            response.put("message", "Email and password are required");
//            return ResponseEntity.badRequest().body(response);
//        }
//
//        try {
//            Authentication authentication = authenticationManager.authenticate(
//                    new UsernamePasswordAuthenticationToken(email,password)
//            );
//            com.example.oauth_demo.model.CustomerUserDetails userDetails =
//                    (com.example.oauth_demo.model.CustomerUserDetails) authentication.getPrincipal();
//
//            String token = jwtUtil.generateToken(userDetails);
//
//            response.put("success", String.valueOf(true));
//            response.put("token", token);
//            return ResponseEntity.ok(response);
//        } catch (AuthenticationException e) {
//            response.put("success", String.valueOf(false));
//            response.put("message", "Invalid email or password");
//            return ResponseEntity.status(400).body(response);
//        }
//
//    }

}
