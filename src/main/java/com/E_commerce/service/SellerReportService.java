package com.E_commerce.service;

import com.E_commerce.model.Seller;
import com.E_commerce.model.SellerReport;

public interface SellerReportService {
    SellerReport getSellerReport(Seller seller);
    SellerReport updateSellerReport(SellerReport sellerReport);
}
