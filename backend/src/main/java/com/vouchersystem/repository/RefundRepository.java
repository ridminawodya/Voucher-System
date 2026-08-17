package com.vouchersystem.repository;

import com.vouchersystem.model.Refund;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface RefundRepository extends MongoRepository<Refund, String> {
}
