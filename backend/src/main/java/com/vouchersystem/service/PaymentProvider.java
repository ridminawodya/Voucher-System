package com.vouchersystem.service;

public interface PaymentProvider {
    String capture(double amount, String source);
    String refund(double amount, String captureReference);
}
