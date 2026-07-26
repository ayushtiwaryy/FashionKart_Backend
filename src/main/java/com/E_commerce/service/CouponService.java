package com.E_commerce.service;

import com.E_commerce.model.Cart;
import com.E_commerce.model.Coupon;
import com.E_commerce.model.User;

import java.util.List;

public interface CouponService {
    Cart applyCoupon(String code, double orderValue, User user) throws Exception;
    Cart removeCoupon(String code,User user) throws Exception;
    Coupon findCouponById(Long  id) throws Exception;
    Coupon createCoupon(Coupon coupon);
    List<Coupon> findAllCoupons();


    void deleteCoupon(Long id) throws Exception;
}
