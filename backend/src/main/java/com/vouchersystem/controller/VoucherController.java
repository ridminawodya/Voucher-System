package com.vouchersystem.controller;

import com.vouchersystem.dto.FinalizeDtos.FinalizeRequest;
import com.vouchersystem.dto.FinalizeDtos.FinalizeResponse;
import com.vouchersystem.dto.FinalizeDtos.ShipToRequest;
import com.vouchersystem.dto.VoucherDtos.VoucherResponse;
import com.vouchersystem.exception.ApiException;
import com.vouchersystem.model.ShipTo;
import com.vouchersystem.service.VoucherService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vouchers")
public class VoucherController {

    private final VoucherService voucherService;

    public VoucherController(VoucherService voucherService) {
        this.voucherService = voucherService;
    }

    @GetMapping("/{id}")
    public VoucherResponse get(@PathVariable String id) {
        return VoucherResponse.from(voucherService.getById(id));
    }

    @PostMapping("/{id}/claim")
    public VoucherResponse claim(@PathVariable String id, Authentication authentication) {
        String userId = (String) authentication.getPrincipal();
        return VoucherResponse.from(voucherService.claim(id, userId));
    }

    @PostMapping("/{id}/ship-to")
    public VoucherResponse setShipTo(
            @PathVariable String id,
            @Valid @RequestBody ShipToRequest req,
            Authentication authentication
    ) {
        String userId = (String) authentication.getPrincipal();
        ShipTo shipTo = parseShipTo(req.shipTo());
        return VoucherResponse.from(voucherService.setShipTo(id, userId, shipTo));
    }

    @PostMapping("/{id}/finalize")
    public FinalizeResponse finalize(
            @PathVariable String id,
            @RequestBody(required = false) FinalizeRequest req,
            Authentication authentication
    ) {
        String userId = (String) authentication.getPrincipal();
        var shipToAddress = req == null ? null : req.shipToAddress();
        return voucherService.finalize(id, userId, shipToAddress);
    }

    private ShipTo parseShipTo(String value) {
        try {
            return ShipTo.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "shipTo must be GIVER or RECIPIENT");
        }
    }
}
