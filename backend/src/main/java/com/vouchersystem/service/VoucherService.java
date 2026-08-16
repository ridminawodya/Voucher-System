package com.vouchersystem.service;

import com.vouchersystem.exception.ApiException;
import com.vouchersystem.model.Voucher;
import com.vouchersystem.model.VoucherStatus;
import com.vouchersystem.repository.VoucherRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class VoucherService {

    private final VoucherRepository voucherRepository;

    public VoucherService(VoucherRepository voucherRepository) {
        this.voucherRepository = voucherRepository;
    }

    public Voucher getById(String id) {
        return voucherRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Voucher not found"));
    }

    public Voucher claim(String id, String recipientUserId) {
        Voucher voucher = getById(id);

        if (voucher.getStatus() != VoucherStatus.PURCHASED) {
            throw new ApiException(HttpStatus.CONFLICT, "Cannot claim voucher in status " + voucher.getStatus());
        }

        voucher.setRecipientId(recipientUserId);
        voucher.setStatus(VoucherStatus.CLAIMED);
        return voucherRepository.save(voucher);
    }
}
