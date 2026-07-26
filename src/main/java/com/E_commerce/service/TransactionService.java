package com.E_commerce.service;

import com.E_commerce.model.Order;
import com.E_commerce.model.Seller;
import com.E_commerce.model.Transaction;

import java.util.List;

public interface TransactionService {
    Transaction createTransaction(Order order);
    List<Transaction> getTransactionsBySellerId(Seller seller);
    List<Transaction> getAllTransactions();
}
