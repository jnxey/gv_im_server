package com.gvchat.im.api.controller;

import com.gvchat.im.api.security.CurrentUser;
import com.gvchat.im.common.dto.PointCreditDto;
import com.gvchat.im.common.dto.PointDebitDto;
import com.gvchat.im.common.dto.PointLedgerQueryDto;
import com.gvchat.im.domain.service.PointsService;
import com.gvchat.im.infrastructure.security.SecurityUser;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/points/accounts")
@com.gvchat.im.api.security.AdminOnly
@RequiredArgsConstructor
public class AdminPointsController {
private final PointsService pointsService;

    @GetMapping("/{userId}/balance")
    public Map<String, Object> getBalance(@PathVariable Long userId) {
        return pointsService.getBalance(userId);
    }

    @GetMapping("/{userId}/ledger")
    public Map<String, Object> listLedger(@PathVariable Long userId, @ModelAttribute PointLedgerQueryDto dto) {
        return pointsService.listLedger(userId, dto);
    }

    @PostMapping("/{userId}/credit")
    public Map<String, Object> credit(@PathVariable Long userId, @RequestBody PointCreditDto dto) {
        return pointsService.credit(userId, dto);
    }

    @PostMapping("/{userId}/debit")
    public Map<String, Object> debit(@PathVariable Long userId, @RequestBody PointDebitDto dto) {
        return pointsService.debit(userId, dto);
    }
}
