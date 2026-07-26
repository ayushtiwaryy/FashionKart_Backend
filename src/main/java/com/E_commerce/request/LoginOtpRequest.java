package com.E_commerce.request;

import com.E_commerce.domain.USER_ROLE;
import lombok.Data;

@Data
public class LoginOtpRequest {
   private String email;
   private String otp;
   private USER_ROLE role;
}
