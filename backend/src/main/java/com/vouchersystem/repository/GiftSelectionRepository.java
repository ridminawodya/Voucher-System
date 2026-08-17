package com.vouchersystem.repository;

import com.vouchersystem.model.GiftSelection;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface GiftSelectionRepository extends MongoRepository<GiftSelection, String> {
    Optional<GiftSelection> findByVoucherIdAndFinalizedAtIsNull(String voucherId);
}
