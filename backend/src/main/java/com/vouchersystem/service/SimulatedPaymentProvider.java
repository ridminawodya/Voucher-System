package com.vouchersystem.service;

import org.springframework.stereotype.Service;

import java.util.UUID;

// Mock payment provider matching a real Stripe adapter's interface,
// so swapping providers later doesn't touch voucher logic.
@Service
public class SimulatedPaymentProvider implements PaymentProvider {

    @Override
    public String capture(double amount, String source) {
        return "sim_capture_" + UUID.randomUUID();
    }

    @Override
    public String refund(double amount, String captureReference) {
        return "sim_refund_" + UUID.randomUUID();
    }
}
