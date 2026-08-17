package com.vouchersystem.dto;

import com.vouchersystem.model.GiftSelection;
import com.vouchersystem.model.LineItem;
import com.vouchersystem.model.ProductSource;
import com.vouchersystem.util.Money;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.time.Instant;
import java.util.List;

public class GiftSelectionDtos {

    public record AddItemRequest(
            @NotBlank String productId,
            @Min(1) int quantity
    ) {}

    public record LineItemResponse(
            String productId,
            ProductSource source,
            String name,
            double price,
            int quantity,
            double subtotal
    ) {
        public static LineItemResponse from(LineItem item) {
            return new LineItemResponse(
                    item.getProductId(),
                    item.getSource(),
                    item.getName(),
                    Money.round(item.getPrice()),
                    item.getQuantity(),
                    Money.round(item.getSubtotal())
            );
        }
    }

    public record SelectionResponse(
            String id,
            String voucherId,
            List<LineItemResponse> lineItems,
            double runningTotal,
            double budgetAmount,
            double remaining,
            Instant finalizedAt
    ) {
        public static SelectionResponse from(GiftSelection s, double budgetAmount) {
            List<LineItemResponse> items = s.getLineItems().stream()
                    .map(LineItemResponse::from)
                    .toList();
            double total = Money.round(s.getRunningTotal());
            return new SelectionResponse(
                    s.getId(),
                    s.getVoucherId(),
                    items,
                    total,
                    Money.round(budgetAmount),
                    Money.round(budgetAmount - total),
                    s.getFinalizedAt()
            );
        }
    }
}
