package com.E_commerce.service;

import com.E_commerce.model.Home;
import com.E_commerce.model.HomeCategory;

import java.util.List;

public interface HomeService {
    public Home createHomePageData(List<HomeCategory> allCategories);
}
