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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/points")
@RequiredArgsConstructor
public class PointsMeController {
private final PointsService pointsService;

    @GetMapping("/balance")
    public Map<String, Object> getBalance(@CurrentUser SecurityUser user) {
        return pointsService.getBalance(user.getId());
    }

    @GetMapping("/ledger")
    public Map<String, Object> listLedger(@CurrentUser SecurityUser user, @ModelAttribute PointLedgerQueryDto dto) {
        return pointsService.listLedger(user.getId(), dto);
    }

    @PostMapping("/credit")
    public Map<String, Object> credit(@CurrentUser SecurityUser user, @RequestBody PointCreditDto dto) {
        return pointsService.credit(user.getId(), dto);
    }

    @PostMapping("/debit")
    public Map<String, Object> debit(@CurrentUser SecurityUser user, @RequestBody PointDebitDto dto) {
        return pointsService.debit(user.getId(), dto);
    }
}
