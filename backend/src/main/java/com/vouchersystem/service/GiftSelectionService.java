package com.vouchersystem.service;

import com.vouchersystem.exception.ApiException;
import com.vouchersystem.model.*;
import com.vouchersystem.repository.GiftSelectionRepository;
import com.vouchersystem.repository.VoucherRepository;
import com.vouchersystem.util.Money;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class GiftSelectionService {

    private final GiftSelectionRepository giftSelectionRepository;
    private final VoucherRepository voucherRepository;
    private final ProductService productService;

    public GiftSelectionService(
            GiftSelectionRepository giftSelectionRepository,
            VoucherRepository voucherRepository,
            ProductService productService
    ) {
        this.giftSelectionRepository = giftSelectionRepository;
        this.voucherRepository = voucherRepository;
        this.productService = productService;
    }

    public GiftSelection getOpenSelection(String voucherId, String requesterId) {
        Voucher voucher = requireOwnedOpenVoucher(voucherId, requesterId);
        return findOrCreateOpenSelection(voucher);
    }

    public GiftSelection addItem(String voucherId, String requesterId, String productId, int quantity) {
        Voucher voucher = requireOwnedOpenVoucher(voucherId, requesterId);
        GiftSelection selection = findOrCreateOpenSelection(voucher);

        Product product = productService.getById(productId);

        selection.getLineItems().stream()
                .filter(li -> li.getProductId().equals(productId))
                .findFirst()
                .ifPresentOrElse(
                        existing -> existing.setQuantity(existing.getQuantity() + quantity),
                        () -> selection.getLineItems().add(new LineItem(
                                product.getId(),
                                product.getSource(),
                                product.getName(),
                                product.getPrice(),
                                quantity
                        ))
                );

        double newTotal = Money.round(selection.getRunningTotal());
        if (newTotal > Money.round(voucher.getBudgetAmount())) {
            throw new ApiException(HttpStatus.CONFLICT, "That would put the cart over your remaining budget");
        }

        markSelecting(voucher);
        return giftSelectionRepository.save(selection);
    }

    public GiftSelection removeItem(String voucherId, String requesterId, String productId) {
        Voucher voucher = requireOwnedOpenVoucher(voucherId, requesterId);
        GiftSelection selection = findOrCreateOpenSelection(voucher);

        selection.getLineItems().removeIf(li -> li.getProductId().equals(productId));

        return giftSelectionRepository.save(selection);
    }

    public GiftSelection updateQuantity(String voucherId, String requesterId, String productId, int quantity) {
        if (quantity <= 0) {
            return removeItem(voucherId, requesterId, productId);
        }

        Voucher voucher = requireOwnedOpenVoucher(voucherId, requesterId);
        GiftSelection selection = findOrCreateOpenSelection(voucher);

        LineItem item = selection.getLineItems().stream()
                .filter(li -> li.getProductId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Item not in cart"));

        int previousQuantity = item.getQuantity();
        item.setQuantity(quantity);

        double newTotal = Money.round(selection.getRunningTotal());
        if (newTotal > Money.round(voucher.getBudgetAmount())) {
            item.setQuantity(previousQuantity);
            throw new ApiException(HttpStatus.CONFLICT, "That would put the cart over your remaining budget");
        }

        return giftSelectionRepository.save(selection);
    }

    private GiftSelection findOrCreateOpenSelection(Voucher voucher) {
        return giftSelectionRepository.findByVoucherIdAndFinalizedAtIsNull(voucher.getId())
                .orElseGet(() -> {
                    GiftSelection selection = new GiftSelection();
                    selection.setVoucherId(voucher.getId());
                    return giftSelectionRepository.save(selection);
                });
    }

    private void markSelecting(Voucher voucher) {
        if (voucher.getStatus() == VoucherStatus.CLAIMED) {
            voucher.setStatus(VoucherStatus.SELECTING);
            voucherRepository.save(voucher);
        }
    }

    private Voucher requireOwnedOpenVoucher(String voucherId, String requesterId) {
        Voucher voucher = voucherRepository.findById(voucherId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Voucher not found"));

        if (!requesterId.equals(voucher.getRecipientId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This voucher isn't yours to edit");
        }

        if (voucher.getStatus() != VoucherStatus.CLAIMED && voucher.getStatus() != VoucherStatus.SELECTING) {
            throw new ApiException(HttpStatus.CONFLICT, "Cannot edit the cart in status " + voucher.getStatus());
        }

        return voucher;
    }
}
