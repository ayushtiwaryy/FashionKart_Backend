package com.E_commerce.service.impl;

import com.E_commerce.config.JwtProvider;
import com.E_commerce.domain.USER_ROLE;
import com.E_commerce.model.Cart;
import com.E_commerce.model.Seller;
import com.E_commerce.model.User;
import com.E_commerce.model.VerificationCode;
import com.E_commerce.repository.CartRepository;
import com.E_commerce.repository.SellerRepository;
import com.E_commerce.repository.UserRepository;
import com.E_commerce.repository.VerificationCodeRepository;
import com.E_commerce.request.LoginRequest;
import com.E_commerce.response.AuthResponse;
import com.E_commerce.response.SignupRequest;
import com.E_commerce.service.AuthService;
import com.E_commerce.service.EmailService;
import com.E_commerce.util.OtpUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String SIGNING_PREFIX = "signing_";
    private static final String SELLER_PREFIX = "seller_";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CartRepository cartRepository;
    private final JwtProvider jwtProvider;
    private final VerificationCodeRepository verificationCodeRepository;
    private final EmailService emailService;
    private final CustomUserServiceImpl customUserService;
    private final SellerRepository sellerRepository;

    @Override
    public String sentLoginOtp(String email, USER_ROLE role) throws Exception {

        boolean isLogin = false;

        if (email.startsWith(SIGNING_PREFIX)) {
            isLogin = true;
            email = email.substring(SIGNING_PREFIX.length());
        }

        if (isLogin) {
            if (role == USER_ROLE.ROLE_SELLER) {
                Seller seller = sellerRepository.findByEmail(email);
                if (seller == null) {
                    throw new Exception("Seller not found");
                }
            } else {
                User user = userRepository.findByEmail(email);
                if (user == null) {
                    throw new Exception("User not found");
                }
            }
        }

        VerificationCode isExist = verificationCodeRepository.findByEmail(email);
        if (isExist != null) {
            verificationCodeRepository.delete(isExist);
        }

        String otp = OtpUtil.generateOtp();
        VerificationCode verificationCode = new VerificationCode();
        verificationCode.setOtp(otp);
        verificationCode.setEmail(email);

        verificationCodeRepository.save(verificationCode);

        String subject = "StyleKart login/signup otp";
        String texts = "Your login/signup otp is " + otp;
        String frontend_url = "http://localhost:5454/verify-seller/";

        emailService.sendVerificationOtpEmail(email, otp, subject, texts, frontend_url);
        return SIGNING_PREFIX;
    }

    @Override
    public String createUser(SignupRequest req) throws Exception {

        // Verify OTP
        VerificationCode verificationCode =
                verificationCodeRepository.findByEmail(req.getEmail());

        if (verificationCode == null || !verificationCode.getOtp().equals(req.getOtp())) {
            throw new Exception("Invalid OTP...");
        }

        USER_ROLE role = req.getRole() != null ? req.getRole() : USER_ROLE.ROLE_CUSTOMER;

        List<GrantedAuthority> authorities = new ArrayList<>();

        if (role == USER_ROLE.ROLE_SELLER) {

            Seller seller = sellerRepository.findByEmail(req.getEmail());

            if (seller == null) {
                Seller createdSeller = new Seller();
                createdSeller.setSellerName(req.getFullName());
                createdSeller.setEmail(req.getEmail());
                createdSeller.setMobile(req.getMobile());
                createdSeller.setPassword(passwordEncoder.encode(req.getOtp()));
                createdSeller.setRole(USER_ROLE.ROLE_SELLER);
                createdSeller.setEmailVerified(true);
                // businessDetails, bankDetails, pickupAddress, GSTIN, accountStatus
                // stay at their defaults (PENDING_VERIFICATION) — filled in later
                // via a separate "complete seller profile" step

                sellerRepository.save(createdSeller);
            }

            authorities.add(new SimpleGrantedAuthority(USER_ROLE.ROLE_SELLER.toString()));

        } else {

            User user = userRepository.findByEmail(req.getEmail());

            if (user == null) {
                User createdUser = new User();
                createdUser.setFullName(req.getFullName());
                createdUser.setEmail(req.getEmail());
                createdUser.setMobile(req.getMobile());
                createdUser.setRole(USER_ROLE.ROLE_CUSTOMER);
                createdUser.setPassword(passwordEncoder.encode(req.getOtp()));

                user = userRepository.save(createdUser);

                Cart cart = new Cart();
                cart.setUser(user);
                cartRepository.save(cart);
            }

            authorities.add(new SimpleGrantedAuthority(USER_ROLE.ROLE_CUSTOMER.toString()));
        }

        // OTP is single-use
        verificationCodeRepository.delete(verificationCode);

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(req.getEmail(), null, authorities);

        SecurityContextHolder.getContext().setAuthentication(authentication);

        return jwtProvider.generateToken(authentication);
    }

    @Override
    public AuthResponse signing(LoginRequest req) {
        String username = req.getEmail();
        String otp = req.getOtp();

        Authentication authentication = authentication(username, otp);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        String token = jwtProvider.generateToken(authentication);
        AuthResponse authResponse = new AuthResponse();
        authResponse.setJwt(token);
        authResponse.setMessage("Login successful");

        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        String roleName = authorities.isEmpty() ? null : authorities.iterator().next().getAuthority();

        authResponse.setRole(USER_ROLE.valueOf(roleName));

        return authResponse;
    }

    private Authentication authentication(String username, String otp) {

        UserDetails userDetails = customUserService.loadUserByUsername(username);

        if (userDetails == null) {
            throw new BadCredentialsException("Invalid username");
        }

        // The "seller_" prefix is only used for role-routing in loadUserByUsername.
        // The OTP is always stored against the PLAIN email, so it must be stripped here.
        String email = username;
        if (email.startsWith(SELLER_PREFIX)) {
            email = email.substring(SELLER_PREFIX.length());
        }

        VerificationCode verificationCode = verificationCodeRepository.findByEmail(email);

        if (verificationCode == null || !verificationCode.getOtp().trim().equals(otp.trim())) {
            throw new BadCredentialsException("Wrong otp");
        }

        return new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities());
    }
}