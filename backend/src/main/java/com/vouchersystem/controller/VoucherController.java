package com.vouchersystem.controller;

import com.vouchersystem.dto.VoucherDtos.VoucherResponse;
import com.vouchersystem.service.VoucherService;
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
}
