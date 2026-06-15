package com.gvchat.im.domain.service;

import com.gvchat.im.common.dto.AdminListMessagesDto;
import com.gvchat.im.common.dto.PageResult;
import com.gvchat.im.domain.entity.Message;
import com.gvchat.im.domain.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminMessageService {
    private final MessageRepository messageRepository;

public PageResult<Message> listMessages(AdminListMessagesDto dto) {
        int page = dto.getPage() != null ? dto.getPage() : 1;
        int pageSize = dto.getPageSize() != null ? dto.getPageSize() : 20;
        Page<Message> result = messageRepository.findAll(PageRequest.of(page - 1, pageSize));
        return PageResult.<Message>builder()
                .items(result.getContent()).total(result.getTotalElements())
                .page(page).pageSize(pageSize).build();
    }
}
