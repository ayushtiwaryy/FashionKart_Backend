package com.E_commerce.service;


import com.E_commerce.domain.AccountStatus;
import com.E_commerce.exception.SellerException;
import com.E_commerce.model.Seller;

import java.util.List;

public interface SellerService {
    Seller getSellerProfile(String jwt) throws Exception;
    Seller createSeller(Seller seller) throws Exception;
    Seller getSellerById(Long id) throws SellerException;
    Seller getSellerByEmail(String email) throws Exception;
    List<Seller> getAllSellers(AccountStatus status);
    Seller updateSeller(Long id,Seller seller) throws Exception;
    void deleteSeller(Long id) throws Exception;
    Seller verifyEmail(String email,String otp) throws Exception;
    Seller updateAccountStatus(Long sellerId,AccountStatus status) throws Exception;
    Seller updateSellerAccountStatus(Long id, AccountStatus status);
}
