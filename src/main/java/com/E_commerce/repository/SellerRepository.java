package com.E_commerce.repository;

import com.E_commerce.domain.AccountStatus;
import com.E_commerce.model.Seller;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SellerRepository extends JpaRepository<Seller,Long> {
    Seller findByEmail(String email);

    List<Seller> findByAccountStatus(AccountStatus status);

}
