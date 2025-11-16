package com.example.oauth_demo.service;

import com.example.oauth_demo.model.CustomerUserDetails;
import com.example.oauth_demo.model.User;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    public User getUserFromAuth(Authentication authentication) {
        CustomerUserDetails userDetails = (CustomerUserDetails) authentication.getPrincipal();
        return userDetails.getUser();
    }
}
