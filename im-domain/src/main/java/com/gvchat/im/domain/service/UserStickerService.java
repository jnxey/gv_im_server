package com.gvchat.im.domain.service;

import com.gvchat.im.common.dto.AddUserStickerDto;
import com.gvchat.im.common.dto.BatchAddUserStickerDto;
import com.gvchat.im.common.dto.PageResult;
import com.gvchat.im.common.exception.ApiException;
import com.gvchat.im.domain.entity.UserSticker;
import com.gvchat.im.domain.repository.UserStickerRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserStickerService {
    private final UserStickerRepository userStickerRepository;

private static final int MAX_STICKERS = 200;

    public List<UserSticker> listByUser(Long userId) {
        return userStickerRepository.findByUserIdOrderBySortOrderAscCreatedAtAsc(userId);
    }

    public UserSticker add(Long userId, AddUserStickerDto dto) {
        if (userStickerRepository.countByUserId(userId) >= MAX_STICKERS) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Sticker limit reached");
        }
        UserSticker sticker = UserSticker.builder()
                .userId(userId).url(dto.getUrl()).thumbnail(dto.getThumbnail())
                .sortOrder(0).createdAt(LocalDateTime.now()).build();
        return userStickerRepository.save(sticker);
    }

    public List<UserSticker> batchAdd(Long userId, BatchAddUserStickerDto dto) {
        return dto.getUrls().stream().map(url -> add(userId, AddUserStickerDto.builder().url(url).build())).toList();
    }

    public void remove(Long userId, Integer id) {
        UserSticker sticker = userStickerRepository.findById(id)
                .filter(s -> s.getUserId().equals(userId))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Sticker not found"));
        userStickerRepository.delete(sticker);
    }

    public PageResult<UserSticker> adminList(int page, int pageSize) {
        Page<UserSticker> result = userStickerRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(page - 1, pageSize));
        return PageResult.<UserSticker>builder()
                .items(result.getContent()).total(result.getTotalElements())
                .page(page).pageSize(pageSize).build();
    }
}
