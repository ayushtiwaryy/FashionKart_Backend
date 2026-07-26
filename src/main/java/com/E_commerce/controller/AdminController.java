package com.E_commerce.controller;

import com.E_commerce.domain.AccountStatus;
import com.E_commerce.model.Seller;
import com.E_commerce.service.SellerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class AdminController {

    private final SellerService sellerService;

    @PatchMapping("/admin/sellers/{id}/status/{status}")
    public ResponseEntity<Seller> updateSellerStatus(@PathVariable Long id, @PathVariable AccountStatus status) throws Exception{
        Seller updateSeller = sellerService.updateSellerAccountStatus(id,status);
        return ResponseEntity.ok(updateSeller);
    }
}
