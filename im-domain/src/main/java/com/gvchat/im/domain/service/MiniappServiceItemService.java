package com.gvchat.im.domain.service;

import com.gvchat.im.common.dto.CreateMiniappServiceItemDto;
import com.gvchat.im.common.dto.PageResult;
import com.gvchat.im.common.dto.UpdateMiniappServiceItemDto;
import com.gvchat.im.common.exception.ApiException;
import com.gvchat.im.domain.entity.MiniappServiceItem;
import com.gvchat.im.domain.repository.MiniappServiceItemRepository;
import com.gvchat.im.domain.repository.MiniappServiceTypeRepository;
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
public class MiniappServiceItemService {
    private final MiniappServiceItemRepository itemRepository;
    private final MiniappServiceTypeRepository typeRepository;

public List<MiniappServiceItem> listPublished() {
        return itemRepository.findByStatusOrderByIsTopDescSortOrderAscIdAsc(true);
    }

    public PageResult<MiniappServiceItem> listByType(Integer typeId, int page, int pageSize) {
        Page<MiniappServiceItem> result = itemRepository.findByTypeId(typeId, PageRequest.of(page - 1, pageSize));
        return PageResult.<MiniappServiceItem>builder()
                .items(result.getContent()).total(result.getTotalElements())
                .page(page).pageSize(pageSize).build();
    }

    public MiniappServiceItem create(CreateMiniappServiceItemDto dto) {
        if (!typeRepository.existsById(dto.getTypeId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Type not found");
        }
        MiniappServiceItem item = MiniappServiceItem.builder()
                .typeId(dto.getTypeId()).name(dto.getName()).link(dto.getLink())
                .introduction(dto.getIntroduction() != null ? dto.getIntroduction() : "")
                .icon(dto.getIcon()).status(dto.getStatus() == null || dto.getStatus() != 0)
                .isTop(dto.getIsTop() != null && dto.getIsTop() != 0)
                .sortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0)
                .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now()).build();
        return itemRepository.save(item);
    }

    public MiniappServiceItem update(Integer id, UpdateMiniappServiceItemDto dto) {
        MiniappServiceItem item = itemRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Item not found"));
        if (dto.getTypeId() != null) item.setTypeId(dto.getTypeId());
        if (dto.getName() != null) item.setName(dto.getName());
        if (dto.getLink() != null) item.setLink(dto.getLink());
        if (dto.getIntroduction() != null) item.setIntroduction(dto.getIntroduction());
        if (dto.getIcon() != null) item.setIcon(dto.getIcon());
        if (dto.getStatus() != null) item.setStatus(dto.getStatus() != 0);
        if (dto.getIsTop() != null) item.setIsTop(dto.getIsTop() != 0);
        if (dto.getSortOrder() != null) item.setSortOrder(dto.getSortOrder());
        item.setUpdatedAt(LocalDateTime.now());
        return itemRepository.save(item);
    }

    public void delete(Integer id) {
        if (!itemRepository.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Item not found");
        }
        itemRepository.deleteById(id);
    }
}
