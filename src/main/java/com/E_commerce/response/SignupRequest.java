package com.E_commerce.response;

import com.E_commerce.domain.USER_ROLE;
import lombok.Data;

@Data
public class SignupRequest {
    private String email;
    private String fullName;
    private String otp;
    private String mobile;
    private USER_ROLE role;

}
