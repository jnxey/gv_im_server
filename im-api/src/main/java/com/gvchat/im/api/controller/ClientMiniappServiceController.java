package com.gvchat.im.api.controller;

import com.gvchat.im.api.security.CurrentUser;
import com.gvchat.im.domain.entity.MiniappServiceItem;
import com.gvchat.im.domain.entity.MiniappServiceType;
import com.gvchat.im.domain.service.MiniappServiceItemService;
import com.gvchat.im.domain.service.MiniappServiceTypeService;
import com.gvchat.im.infrastructure.security.SecurityUser;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/miniapp/services")
@RequiredArgsConstructor
public class ClientMiniappServiceController {
private final MiniappServiceTypeService miniappServiceTypeService;
    private final MiniappServiceItemService miniappServiceItemService;

    @GetMapping
    public Map<String, Object> listPublished() {
        List<MiniappServiceType> types = miniappServiceTypeService.listAll();
        List<MiniappServiceItem> items = miniappServiceItemService.listPublished();
        Map<String, Object> result = new HashMap<>();
        result.put("types", types);
        result.put("items", items);
        return result;
    }
}
