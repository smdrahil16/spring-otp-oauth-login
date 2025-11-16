package com.example.oauth_demo.config;

import com.example.oauth_demo.model.CustomerUserDetails;
import com.example.oauth_demo.model.User;
import com.example.oauth_demo.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Component
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    public OAuth2LoginSuccessHandler(UserRepository userRepository, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication)
            throws IOException, ServletException {

        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

        // Google sends email in attributes
        String email = (String) oAuth2User.getAttributes().get("email");
        if (email == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "No email received from Google");
            return;
        }

        // Find or auto-create user
        Optional<User> optionalUser = userRepository.findByEmail(email);
        User user = optionalUser.orElseGet(() -> {
            User newUser = new User();
            newUser.setEmail(email);
            return userRepository.save(newUser);
        });

        // Generate JWT using same logic as OTP login
        CustomerUserDetails userDetails = new CustomerUserDetails(user);
        String jwtToken = jwtUtil.generateToken(userDetails);

        // Send token to frontend as query param
        String redirectUrl = "http://localhost:3000/oauth2/success?token=" +
                URLEncoder.encode(jwtToken, StandardCharsets.UTF_8);

        response.sendRedirect(redirectUrl);
    }
}
