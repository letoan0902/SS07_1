package com.bank.digital.transaction.service;

import org.springframework.stereotype.Service;

@Service
public class TransactionService {

    public boolean processPayment(String accountNumber, double amount) {
        System.out.println("SERVICE: Đang xử lý thanh toán cho tài khoản " + accountNumber
                + " với số tiền " + amount);
        try {
            Thread.sleep(150);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return true;
    }

    public boolean transferMoney(String fromAccount, String toAccount, double amount) {
        System.out.println("SERVICE: Chuyển " + amount + " từ " + fromAccount + " sang " + toAccount);
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return true;
    }

    public double checkBalance(String accountNumber) {
        System.out.println("SERVICE: Kiểm tra số dư tài khoản " + accountNumber);
        try {
            Thread.sleep(80);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return 1_000_000.0;
    }
}
