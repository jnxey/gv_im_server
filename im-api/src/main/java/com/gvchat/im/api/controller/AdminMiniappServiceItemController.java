package com.gvchat.im.api.controller;

import com.gvchat.im.api.security.CurrentUser;
import com.gvchat.im.common.dto.CreateMiniappServiceItemDto;
import com.gvchat.im.common.dto.PageResult;
import com.gvchat.im.common.dto.UpdateMiniappServiceItemDto;
import com.gvchat.im.domain.entity.MiniappServiceItem;
import com.gvchat.im.domain.service.MiniappServiceItemService;
import com.gvchat.im.infrastructure.security.SecurityUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/miniapp/services")
@com.gvchat.im.api.security.AdminOnly
@RequiredArgsConstructor
public class AdminMiniappServiceItemController {
private final MiniappServiceItemService miniappServiceItemService;

    @GetMapping
    public PageResult<MiniappServiceItem> list(
            @RequestParam Integer typeId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        return miniappServiceItemService.listByType(typeId, page, pageSize);
    }

    @PostMapping
    public MiniappServiceItem create(@Valid @RequestBody CreateMiniappServiceItemDto dto) {
        return miniappServiceItemService.create(dto);
    }

    @PutMapping("/{id}")
    public MiniappServiceItem update(@PathVariable Integer id, @Valid @RequestBody UpdateMiniappServiceItemDto dto) {
        return miniappServiceItemService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        miniappServiceItemService.delete(id);
    }
}
