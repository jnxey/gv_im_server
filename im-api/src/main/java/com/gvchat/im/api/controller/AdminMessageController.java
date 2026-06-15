package com.gvchat.im.api.controller;

import com.gvchat.im.api.security.CurrentUser;
import com.gvchat.im.common.dto.AdminListMessagesDto;
import com.gvchat.im.common.dto.PageResult;
import com.gvchat.im.domain.entity.Message;
import com.gvchat.im.domain.service.AdminMessageService;
import com.gvchat.im.infrastructure.security.SecurityUser;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/messages")
@com.gvchat.im.api.security.AdminOnly
@RequiredArgsConstructor
public class AdminMessageController {
private final AdminMessageService adminMessageService;

    @GetMapping
    public PageResult<Message> list(@ModelAttribute AdminListMessagesDto dto) {
        return adminMessageService.listMessages(dto);
    }
}
