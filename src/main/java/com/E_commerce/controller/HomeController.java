package com.E_commerce.controller;

import com.E_commerce.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping
    public ApiResponse HomeControllerHandler(){
        ApiResponse apiResponse = new ApiResponse("Item added to cart successfully", true);
        apiResponse.setMessage(
                "Welcome to ecommerce website"
        );
        return apiResponse;
    }
}
