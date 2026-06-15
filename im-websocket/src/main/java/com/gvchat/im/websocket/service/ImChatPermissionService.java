package com.gvchat.im.websocket.service;

import com.gvchat.im.common.enums.ChatType;
import com.gvchat.im.domain.service.AppConfigService;
import com.gvchat.im.domain.service.FriendService;
import com.gvchat.im.domain.service.GroupService;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
public class ImChatPermissionService {
    private final FriendService friendService;
    private final GroupService groupService;
    private final AppConfigService appConfigService;

    public ImChatPermissionService(@Lazy FriendService friendService,
                                   @Lazy GroupService groupService,
                                   AppConfigService appConfigService) {
        this.friendService = friendService;
        this.groupService = groupService;
        this.appConfigService = appConfigService;
    }

    public Map<String, Object> assertCanSend(Long userId, ChatType chatType, String toId) {
        long peerNumeric;
        try {
            peerNumeric = Long.parseLong(toId);
        } catch (NumberFormatException e) {
            return fail("Invalid recipient id");
        }
        if (chatType == ChatType.PRIVATE) {
            if (!appConfigService.getBool("feature.privateChatEnabled")) {
                return fail("私聊功能已关闭");
            }
            if (!friendService.areFriends(userId, peerNumeric)) {
                return fail("Not friends, cannot send message");
            }
            return ok();
        }
        if (chatType == ChatType.GROUP) {
            if (!appConfigService.getBool("feature.groupChatEnabled")) {
                return fail("群聊功能已关闭");
            }
            if (!groupService.isMember(peerNumeric, userId)) {
                return fail("Not a group member");
            }
            if (groupService.isMuted(peerNumeric, userId)) {
                return fail("You are muted in this group");
            }
            return ok();
        }
        return fail("Unsupported chat type");
    }

    private Map<String, Object> ok() {
        Map<String, Object> m = new HashMap<>();
        m.put("ok", true);
        return m;
    }

    private Map<String, Object> fail(String message) {
        Map<String, Object> m = new HashMap<>();
        m.put("ok", false);
        m.put("eventMessage", message);
        return m;
    }
}
