package com.gvchat.im.domain.service;

import com.gvchat.im.common.dto.AdminListFriendsDto;
import com.gvchat.im.common.dto.PageResult;
import com.gvchat.im.domain.entity.Friend;
import com.gvchat.im.domain.repository.FriendRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminFriendService {
    private final FriendRepository friendRepository;

public PageResult<Friend> listFriends(AdminListFriendsDto dto) {
        int page = dto.getPage() != null ? dto.getPage() : 1;
        int pageSize = dto.getPageSize() != null ? dto.getPageSize() : 20;
        Page<Friend> result = friendRepository.findAll(PageRequest.of(page - 1, pageSize));
        return PageResult.<Friend>builder()
                .items(result.getContent()).total(result.getTotalElements())
                .page(page).pageSize(pageSize).build();
    }
}
