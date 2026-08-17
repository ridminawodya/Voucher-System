package com.vouchersystem.controller;

import com.vouchersystem.dto.GiftSelectionDtos.*;
import com.vouchersystem.model.Voucher;
import com.vouchersystem.repository.VoucherRepository;
import com.vouchersystem.service.GiftSelectionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.vouchersystem.exception.ApiException;

@RestController
@RequestMapping("/api/vouchers/{voucherId}/cart")
public class GiftSelectionController {

    private final GiftSelectionService giftSelectionService;
    private final VoucherRepository voucherRepository;

    public GiftSelectionController(GiftSelectionService giftSelectionService, VoucherRepository voucherRepository) {
        this.giftSelectionService = giftSelectionService;
        this.voucherRepository = voucherRepository;
    }

    @GetMapping
    public SelectionResponse get(@PathVariable String voucherId, Authentication authentication) {
        String userId = (String) authentication.getPrincipal();
        var selection = giftSelectionService.getOpenSelection(voucherId, userId);
        return SelectionResponse.from(selection, budgetOf(voucherId));
    }

    @PostMapping("/items")
    public SelectionResponse addItem(
            @PathVariable String voucherId,
            @Valid @RequestBody AddItemRequest req,
            Authentication authentication
    ) {
        String userId = (String) authentication.getPrincipal();
        var selection = giftSelectionService.addItem(voucherId, userId, req.productId(), req.quantity());
        return SelectionResponse.from(selection, budgetOf(voucherId));
    }

    @PutMapping("/items/{productId}")
    public SelectionResponse updateQuantity(
            @PathVariable String voucherId,
            @PathVariable String productId,
            @RequestParam int quantity,
            Authentication authentication
    ) {
        String userId = (String) authentication.getPrincipal();
        var selection = giftSelectionService.updateQuantity(voucherId, userId, productId, quantity);
        return SelectionResponse.from(selection, budgetOf(voucherId));
    }

    @DeleteMapping("/items/{productId}")
    public SelectionResponse removeItem(
            @PathVariable String voucherId,
            @PathVariable String productId,
            Authentication authentication
    ) {
        String userId = (String) authentication.getPrincipal();
        var selection = giftSelectionService.removeItem(voucherId, userId, productId);
        return SelectionResponse.from(selection, budgetOf(voucherId));
    }

    private double budgetOf(String voucherId) {
        Voucher voucher = voucherRepository.findById(voucherId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Voucher not found"));
        return voucher.getBudgetAmount();
    }
}
