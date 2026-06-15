package com.gvchat.im.api.controller;

import com.gvchat.im.api.security.CurrentUser;
import com.gvchat.im.common.dto.ClearGroupChatDto;
import com.gvchat.im.common.dto.ClearPrivateChatDto;
import com.gvchat.im.common.dto.MessageHistoryDto;
import com.gvchat.im.common.dto.ReadReceiptDto;
import com.gvchat.im.common.dto.RecallMessageDto;
import com.gvchat.im.common.dto.SearchMessageDto;
import com.gvchat.im.domain.entity.Message;
import com.gvchat.im.domain.service.MessageService;
import com.gvchat.im.infrastructure.security.SecurityUser;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/messages")
@RequiredArgsConstructor
public class MessageController {
private final MessageService messageService;

    @GetMapping("/history")
    public List<Message> getHistory(@CurrentUser SecurityUser user, @ModelAttribute MessageHistoryDto dto) {
        return messageService.getHistory(user.getId(), dto);
    }

    @GetMapping("/search")
    public Map<String, Object> search(@CurrentUser SecurityUser user, @ModelAttribute SearchMessageDto dto) {
        return messageService.searchMessages(user.getId(), dto);
    }

    @GetMapping("/offline")
    public List<Message> getOfflineMessages(@CurrentUser SecurityUser user) {
        return messageService.getOfflineMessages(user.getId());
    }

    @PostMapping("/clear-private")
    public Map<String, Object> clearPrivateChat(@CurrentUser SecurityUser user, @Valid @RequestBody ClearPrivateChatDto dto) {
        return messageService.clearPrivateChatWithFriend(user.getId(), dto.getPeerId());
    }

    @PostMapping("/clear-group")
    public Map<String, Object> clearGroupChat(@CurrentUser SecurityUser user, @Valid @RequestBody ClearGroupChatDto dto) {
        return messageService.clearGroupChatAsOwner(user.getId(), dto.getGroupId());
    }

    @PostMapping("/delete-for-everyone")
    public Map<String, Object> deleteMessageForEveryone(@CurrentUser SecurityUser user, @Valid @RequestBody RecallMessageDto dto) {
        Map<String, Object> meta = messageService.deleteMessageForEveryone(user.getId(), dto.getMsgId());
        meta.put("ok", true);
        return meta;
    }

    @PostMapping("/read")
    public Map<String, Object> markAsRead(@CurrentUser SecurityUser user, @Valid @RequestBody ReadReceiptDto dto) {
        return messageService.markAsRead(user.getId(), dto.getMsgIds());
    }
}
