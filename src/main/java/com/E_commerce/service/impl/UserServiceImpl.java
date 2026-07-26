package com.E_commerce.service.impl;

import com.E_commerce.config.JwtProvider;
import com.E_commerce.model.User;
import com.E_commerce.repository.UserRepository;
import com.E_commerce.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final JwtProvider jwtProvider;

    @Override
    public User findUserByJwtToken(String jwt) throws Exception {
        String email=jwtProvider.getEmailFromJwtToken(jwt);
       User user =  this.findUserByEmail(email);

       return user;
    }

    @Override
    public User findUserByEmail(String email) throws Exception {
        User user = userRepository.findByEmail(email);
        if(user == null){
            throw new Exception("user Not found with email - "+ email);
        }
        return user;
    }
}
