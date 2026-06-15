package com.gvchat.im.api.controller;

import com.gvchat.im.api.security.CurrentUser;
import com.gvchat.im.common.dto.BatchSortMiniappServiceTypesDto;
import com.gvchat.im.common.dto.CreateMiniappServiceTypeDto;
import com.gvchat.im.common.dto.UpdateMiniappServiceTypeDto;
import com.gvchat.im.domain.entity.MiniappServiceType;
import com.gvchat.im.domain.service.MiniappServiceTypeService;
import com.gvchat.im.infrastructure.security.SecurityUser;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/miniapp/service-types")
@com.gvchat.im.api.security.AdminOnly
@RequiredArgsConstructor
public class AdminMiniappServiceTypeController {
private final MiniappServiceTypeService miniappServiceTypeService;

    @GetMapping
    public List<MiniappServiceType> list() {
        return miniappServiceTypeService.listAll();
    }

    @PostMapping
    public MiniappServiceType create(@Valid @RequestBody CreateMiniappServiceTypeDto dto) {
        return miniappServiceTypeService.create(dto);
    }

    @PutMapping("/{id}")
    public MiniappServiceType update(@PathVariable Integer id, @Valid @RequestBody UpdateMiniappServiceTypeDto dto) {
        return miniappServiceTypeService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        miniappServiceTypeService.delete(id);
    }

    @PostMapping("/sort")
    public Map<String, Boolean> batchSort(@Valid @RequestBody BatchSortMiniappServiceTypesDto dto) {
        miniappServiceTypeService.batchSort(dto);
        return Map.of("ok", true);
    }
}
