package com.E_commerce.service;

import com.E_commerce.domain.USER_ROLE;
import com.E_commerce.request.LoginRequest;
import com.E_commerce.response.AuthResponse;
import com.E_commerce.response.SignupRequest;

public interface AuthService {

    String sentLoginOtp(String email, USER_ROLE role) throws Exception;
    String createUser(SignupRequest req) throws Exception;
    AuthResponse signing(LoginRequest req);
}
