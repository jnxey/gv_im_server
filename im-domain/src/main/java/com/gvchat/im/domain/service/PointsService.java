package com.gvchat.im.domain.service;

import com.gvchat.im.common.dto.PointCreditDto;
import com.gvchat.im.common.dto.PointDebitDto;
import com.gvchat.im.common.dto.PointLedgerQueryDto;
import com.gvchat.im.common.enums.PointEntryType;
import com.gvchat.im.common.exception.ApiException;
import com.gvchat.im.domain.entity.PointAccount;
import com.gvchat.im.domain.entity.PointLedger;
import com.gvchat.im.domain.entity.User;
import com.gvchat.im.domain.repository.PointAccountRepository;
import com.gvchat.im.domain.repository.PointLedgerRepository;
import com.gvchat.im.domain.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class PointsService {
    private final PointAccountRepository accountRepository;
    private final PointLedgerRepository ledgerRepository;
    private final UserRepository userRepository;

    private static final long UINT32_MAX = 4_294_967_295L;

    public PointAccount ensureAccountExists(Long userId) {
        return accountRepository.findByUserId(userId).orElseGet(() -> {
            if (!userRepository.existsById(userId)) {
                throw new ApiException(HttpStatus.NOT_FOUND, "User not found");
            }
            try {
                PointAccount created = PointAccount.builder()
                        .userId(userId).balance(0)
                        .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now()).build();
                return accountRepository.save(created);
            } catch (DataIntegrityViolationException e) {
                return accountRepository.findByUserId(userId)
                        .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Account create failed"));
            }
        });
    }

    public Map<String, Object> getBalance(Long userId) {
        PointAccount account = ensureAccountExists(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("userId", userId);
        result.put("balance", account.getBalance());
        return result;
    }

    public Map<String, Object> credit(Long userId, PointCreditDto dto) {
        ensureAccountExists(userId);
        PointAccount account = accountRepository.findByUserIdForUpdate(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Account not found"));
        int newBalance = account.getBalance() + dto.getAmount();
        if ((long) newBalance > UINT32_MAX) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Balance overflow");
        }
        account.setBalance(newBalance);
        account.setUpdatedAt(LocalDateTime.now());
        accountRepository.save(account);
        persistLedger(userId, PointEntryType.CREDIT, dto.getAmount(), newBalance, dto.getReason());
        return ledgerResult(userId, newBalance, dto.getAmount(), PointEntryType.CREDIT);
    }

    public Map<String, Object> debit(Long userId, PointDebitDto dto) {
        ensureAccountExists(userId);
        PointAccount account = accountRepository.findByUserIdForUpdate(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Account not found"));
        if (account.getBalance() < dto.getAmount()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Insufficient balance");
        }
        int newBalance = account.getBalance() - dto.getAmount();
        account.setBalance(newBalance);
        account.setUpdatedAt(LocalDateTime.now());
        accountRepository.save(account);
        persistLedger(userId, PointEntryType.DEBIT, dto.getAmount(), newBalance, dto.getReason());
        return ledgerResult(userId, newBalance, dto.getAmount(), PointEntryType.DEBIT);
    }

    public Map<String, Object> listLedger(Long userId, PointLedgerQueryDto query) {
        ensureAccountExists(userId);
        int page = query.getPage() != null ? query.getPage() : 1;
        int pageSize = query.getPageSize() != null ? query.getPageSize() : 20;
        Page<PointLedger> result;
        if (query.getEntryType() != null) {
            result = ledgerRepository.findByUserIdAndEntryTypeOrderByCreatedAtDesc(
                    userId, query.getEntryType(), PageRequest.of(page - 1, pageSize));
        } else {
            result = ledgerRepository.findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(page - 1, pageSize));
        }
        Map<String, Object> map = new HashMap<>();
        map.put("userId", userId);
        map.put("items", result.getContent());
        map.put("total", result.getTotalElements());
        map.put("page", page);
        map.put("pageSize", pageSize);
        return map;
    }

    private void persistLedger(Long userId, PointEntryType type, int amount, int balanceAfter, String reason) {
        ledgerRepository.save(PointLedger.builder()
                .userId(userId).entryType(type).amount(amount)
                .balanceAfter(balanceAfter).reason(reason)
                .createdAt(LocalDateTime.now()).build());
    }

    private Map<String, Object> ledgerResult(Long userId, int balance, int amount, PointEntryType type) {
        Map<String, Object> m = new HashMap<>();
        m.put("userId", userId);
        m.put("balance", balance);
        m.put("amount", amount);
        m.put("entryType", type);
        return m;
    }
}
