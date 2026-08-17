package com.vouchersystem.dto;

import com.vouchersystem.model.ShipTo;
import com.vouchersystem.model.Voucher;
import com.vouchersystem.model.VoucherStatus;
import com.vouchersystem.util.Money;

import java.time.Instant;

public class VoucherDtos {

    public record VoucherResponse(
            String id,
            String giverId,
            String recipientId,
            String recipientContact,
            double budgetAmount,
            double spentAmount,
            VoucherStatus status,
            ShipTo shipToDefault,
            ShipTo shipToFinal,
            Instant createdAt,
            Instant expiresAt
    ) {
        public static VoucherResponse from(Voucher v) {
            return new VoucherResponse(
                    v.getId(),
                    v.getGiverId(),
                    v.getRecipientId(),
                    v.getRecipientContact(),
                    Money.round(v.getBudgetAmount()),
                    Money.round(v.getSpentAmount()),
                    v.getStatus(),
                    v.getShipToDefault(),
                    v.getShipToFinal(),
                    v.getCreatedAt(),
                    v.getExpiresAt()
            );
        }
    }
}
