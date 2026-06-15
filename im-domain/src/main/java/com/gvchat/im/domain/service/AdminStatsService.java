package com.gvchat.im.domain.service;

import com.gvchat.im.common.dto.StatsQueryDto;
import com.gvchat.im.domain.repository.FriendRepository;
import com.gvchat.im.domain.repository.GroupRepository;
import com.gvchat.im.domain.repository.MessageRepository;
import com.gvchat.im.domain.repository.ReportRepository;
import com.gvchat.im.domain.repository.UserRepository;
import com.gvchat.im.domain.service.AdminUserService;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminStatsService {
    private final UserRepository userRepository;
    private final FriendRepository friendRepository;
    private final GroupRepository groupRepository;
    private final MessageRepository messageRepository;
    private final ReportRepository reportRepository;
    private final AdminUserService adminUserService;

public Map<String, Object> getOverview() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("userCount", userRepository.count());
        stats.put("todayNewUsers", adminUserService.getTodayNewUsers());
        stats.put("friendCount", friendRepository.count());
        stats.put("groupCount", groupRepository.count());
        stats.put("messageCount", messageRepository.count());
        stats.put("pendingReports", reportRepository.countByStatus(com.gvchat.im.common.enums.ReportStatus.PENDING));
        return stats;
    }

    public Map<String, Object> getTrend(StatsQueryDto dto) {
        int days = dto.getDays() != null ? dto.getDays() : 7;
        LocalDateTime since = LocalDateTime.now().minusDays(days);
        Map<String, Object> trend = new HashMap<>();
        trend.put("newUsers", userRepository.findAll().stream().filter(u -> u.getCreatedAt() != null && u.getCreatedAt().isAfter(since)).count());
        trend.put("newFriends", friendRepository.countByCreatedAtAfter(since));
        trend.put("newGroups", groupRepository.countByCreatedAtAfter(since));
        trend.put("newMessages", messageRepository.countByCreatedAtAfter(since));
        trend.put("days", days);
        return trend;
    }
}
