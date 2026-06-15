package com.gvchat.im.api.controller;

import com.gvchat.im.api.security.CurrentUser;
import com.gvchat.im.common.exception.ApiException;
import com.gvchat.im.domain.service.AppConfigService;
import com.gvchat.im.infrastructure.security.SecurityUser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/upload")
@RequiredArgsConstructor
public class UploadController {
private static final Set<String> ALLOWED_SCOPES = Set.of("chat", "profile", "emoji", "applet");
    private final AppConfigService appConfigService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> upload(@CurrentUser SecurityUser user,
                                      @RequestParam("file") MultipartFile file,
                                      @RequestParam(value = "scope", defaultValue = "chat") String scope) throws IOException {
        String normalized = scope.trim().toLowerCase();
        if (!ALLOWED_SCOPES.contains(normalized)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid upload scope");
        }
        LocalDate now = LocalDate.now();
        String relativeDir = normalized + "/" + now.getYear() + "/" + String.format("%02d", now.getMonthValue());
        Path dir = Paths.get("uploads", relativeDir.split("/"));
        Files.createDirectories(dir);
        String ext = "";
        String original = file.getOriginalFilename();
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf('.'));
        }
        String filename = UUID.randomUUID() + ext;
        Path target = dir.resolve(filename);
        file.transferTo(target);
        String url = "/uploads/" + relativeDir + "/" + filename;
        Map<String, Object> result = new HashMap<>();
        result.put("url", url);
        result.put("scope", normalized);
        return result;
    }
}
