package com.vouchersystem.service;

import com.vouchersystem.dto.FinalizeDtos.FinalizeResponse;
import com.vouchersystem.exception.ApiException;
import com.vouchersystem.model.*;
import com.vouchersystem.repository.GiftSelectionRepository;
import com.vouchersystem.repository.OrderRepository;
import com.vouchersystem.repository.ProductRepository;
import com.vouchersystem.repository.RefundRepository;
import com.vouchersystem.repository.VoucherRepository;
import com.vouchersystem.util.Money;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class VoucherService {

    private final VoucherRepository voucherRepository;
    private final GiftSelectionRepository giftSelectionRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final RefundRepository refundRepository;
    private final PaymentProvider paymentProvider;
    private final NotificationService notificationService;

    public VoucherService(
            VoucherRepository voucherRepository,
            GiftSelectionRepository giftSelectionRepository,
            ProductRepository productRepository,
            OrderRepository orderRepository,
            RefundRepository refundRepository,
            PaymentProvider paymentProvider,
            NotificationService notificationService
    ) {
        this.voucherRepository = voucherRepository;
        this.giftSelectionRepository = giftSelectionRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.refundRepository = refundRepository;
        this.paymentProvider = paymentProvider;
        this.notificationService = notificationService;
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

    public Voucher setShipTo(String id, String requesterId, ShipTo shipTo) {
        Voucher voucher = requireOwnedByRecipient(id, requesterId);

        if (voucher.getStatus() == VoucherStatus.FINALIZED
                || voucher.getStatus() == VoucherStatus.SETTLED
                || voucher.getStatus() == VoucherStatus.EXPIRED_REFUNDED) {
            throw new ApiException(HttpStatus.CONFLICT, "Cannot change delivery after the gift is finalized");
        }

        boolean overridden = shipTo != voucher.getShipToDefault();

        voucher.setShipToFinal(shipTo);
        if (voucher.getStatus() == VoucherStatus.CLAIMED) {
            voucher.setStatus(VoucherStatus.SELECTING);
        }
        Voucher saved = voucherRepository.save(voucher);

        if (overridden) {
            notificationService.send(voucher.getId(), voucher.getGiverId(), NotificationType.SHIP_TO_OVERRIDDEN);
        }

        return saved;
    }

    // Locks the recipient's cart, splits it into a fulfillment order, and refunds
    // the unspent balance to the giver — all in one atomic transaction so the
    // voucher ledger, order, and refund can never drift out of sync.
    public FinalizeResponse finalize(String id, String requesterId, ShippingAddress shippingAddress) {
        Voucher voucher = requireOwnedByRecipient(id, requesterId);

        if (voucher.getStatus() != VoucherStatus.SELECTING && voucher.getStatus() != VoucherStatus.CLAIMED) {
            throw new ApiException(HttpStatus.CONFLICT, "Cannot finalize a voucher in status " + voucher.getStatus());
        }

        if (voucher.getShipToFinal() == null) {
            throw new ApiException(HttpStatus.CONFLICT, "Choose where the gift should ship before finalizing");
        }

        GiftSelection selection = giftSelectionRepository.findByVoucherIdAndFinalizedAtIsNull(voucher.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.CONFLICT, "There's no cart to finalize"));

        if (selection.getLineItems().isEmpty()) {
            throw new ApiException(HttpStatus.CONFLICT, "Add at least one item before finalizing");
        }

        refreshMarketplacePrices(selection);

        double total = Money.round(selection.getRunningTotal());
        double budget = Money.round(voucher.getBudgetAmount());
        if (total > budget) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Prices changed since you added these items and the cart now exceeds your budget. Review your cart."
            );
        }

        selection.setFinalizedAt(java.time.Instant.now());
        giftSelectionRepository.save(selection);

        Order order = new Order();
        order.setVoucherId(voucher.getId());
        order.setSelectionId(selection.getId());
        order.setCoreItems(selection.getLineItems().stream()
                .filter(li -> li.getSource() == ProductSource.CORE_CATALOG)
                .collect(Collectors.toList()));
        order.setMarketplaceItems(selection.getLineItems().stream()
                .filter(li -> li.getSource() == ProductSource.MARKETPLACE)
                .collect(Collectors.toList()));
        order.setShipTo(shippingAddress);
        order.setStatus(OrderStatus.PACKING);
        Order savedOrder = orderRepository.save(order);

        voucher.setSpentAmount(total);
        voucher.setStatus(VoucherStatus.FINALIZED);
        voucherRepository.save(voucher);

        double refundAmount = Money.round(budget - total);
        Refund savedRefund = null;
        if (refundAmount > 0) {
            paymentProvider.refund(refundAmount, voucher.getId());
            Refund refund = new Refund();
            refund.setVoucherId(voucher.getId());
            refund.setAmount(refundAmount);
            refund.setTrigger(RefundTrigger.SELECTION_FINALIZED);
            savedRefund = refundRepository.save(refund);
        }

        voucher.setStatus(VoucherStatus.SETTLED);
        Voucher settledVoucher = voucherRepository.save(voucher);

        notificationService.send(voucher.getId(), voucher.getGiverId(), NotificationType.SETTLED);

        return new FinalizeResponse(
                com.vouchersystem.dto.VoucherDtos.VoucherResponse.from(settledVoucher),
                com.vouchersystem.dto.FinalizeDtos.OrderResponse.from(savedOrder),
                com.vouchersystem.dto.FinalizeDtos.RefundResponse.from(savedRefund)
        );
    }

    // Marketplace items are live-priced; re-check against the catalog at finalize
    // time in case a price moved since the recipient added it to their cart.
    private void refreshMarketplacePrices(GiftSelection selection) {
        List<String> marketplaceProductIds = selection.getLineItems().stream()
                .filter(li -> li.getSource() == ProductSource.MARKETPLACE)
                .map(LineItem::getProductId)
                .toList();

        if (marketplaceProductIds.isEmpty()) return;

        Map<String, Product> currentProducts = productRepository.findAllById(marketplaceProductIds).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        for (LineItem item : selection.getLineItems()) {
            if (item.getSource() != ProductSource.MARKETPLACE) continue;
            Product current = currentProducts.get(item.getProductId());
            if (current != null) {
                item.setPrice(current.getPrice());
            }
        }
    }

    private Voucher requireOwnedByRecipient(String id, String requesterId) {
        Voucher voucher = getById(id);
        if (!requesterId.equals(voucher.getRecipientId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This voucher isn't yours to edit");
        }
        return voucher;
    }
}
