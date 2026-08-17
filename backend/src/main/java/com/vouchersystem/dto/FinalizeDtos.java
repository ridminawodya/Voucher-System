package com.vouchersystem.dto;

import com.vouchersystem.model.Order;
import com.vouchersystem.model.Refund;
import com.vouchersystem.model.ShippingAddress;
import com.vouchersystem.model.Voucher;
import com.vouchersystem.util.Money;
import jakarta.validation.constraints.NotBlank;

public class FinalizeDtos {

    public record ShipToRequest(
            @NotBlank String shipTo // "GIVER" or "RECIPIENT"
    ) {}

    public record FinalizeRequest(
            ShippingAddress shipToAddress
    ) {}

    public record FinalizeResponse(
            VoucherDtos.VoucherResponse voucher,
            OrderResponse order,
            RefundResponse refund
    ) {}

    public record OrderResponse(
            String id,
            String status,
            int coreItemCount,
            int marketplaceItemCount
    ) {
        public static OrderResponse from(Order o) {
            return new OrderResponse(
                    o.getId(),
                    o.getStatus().name(),
                    o.getCoreItems() == null ? 0 : o.getCoreItems().size(),
                    o.getMarketplaceItems() == null ? 0 : o.getMarketplaceItems().size()
            );
        }
    }

    public record RefundResponse(
            String id,
            double amount
    ) {
        public static RefundResponse from(Refund r) {
            if (r == null) return null;
            return new RefundResponse(r.getId(), Money.round(r.getAmount()));
        }
    }
}
