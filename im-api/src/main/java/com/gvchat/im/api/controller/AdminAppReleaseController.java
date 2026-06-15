package com.gvchat.im.api.controller;

import com.gvchat.im.api.security.CurrentUser;
import com.gvchat.im.common.dto.AdminListAppReleasesDto;
import com.gvchat.im.common.dto.CreateAppReleaseDto;
import com.gvchat.im.common.dto.PageResult;
import com.gvchat.im.common.dto.UpdateAppReleaseDto;
import com.gvchat.im.domain.entity.AppRelease;
import com.gvchat.im.domain.service.AppReleaseService;
import com.gvchat.im.infrastructure.security.SecurityUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/app-releases")
@com.gvchat.im.api.security.AdminOnly
@RequiredArgsConstructor
public class AdminAppReleaseController {
private final AppReleaseService appReleaseService;

    @GetMapping
    public PageResult<AppRelease> list(@ModelAttribute AdminListAppReleasesDto dto) {
        return appReleaseService.list(dto);
    }

    @PostMapping
    public AppRelease create(@Valid @RequestBody CreateAppReleaseDto dto) {
        return appReleaseService.create(dto);
    }

    @PutMapping("/{id}")
    public AppRelease update(@PathVariable Integer id, @Valid @RequestBody UpdateAppReleaseDto dto) {
        return appReleaseService.update(id, dto);
    }
}
