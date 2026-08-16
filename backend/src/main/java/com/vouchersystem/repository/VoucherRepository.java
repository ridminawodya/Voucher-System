package com.vouchersystem.repository;

import com.vouchersystem.model.Voucher;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface VoucherRepository extends MongoRepository<Voucher, String> {
}
