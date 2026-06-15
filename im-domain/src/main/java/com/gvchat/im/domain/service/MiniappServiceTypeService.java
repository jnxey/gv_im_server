package com.gvchat.im.domain.service;

import com.gvchat.im.common.dto.BatchSortMiniappServiceTypesDto;
import com.gvchat.im.common.dto.CreateMiniappServiceTypeDto;
import com.gvchat.im.common.dto.SortOrderItemDto;
import com.gvchat.im.common.dto.UpdateMiniappServiceTypeDto;
import com.gvchat.im.common.exception.ApiException;
import com.gvchat.im.domain.entity.MiniappServiceType;
import com.gvchat.im.domain.repository.MiniappServiceTypeRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class MiniappServiceTypeService {
    private final MiniappServiceTypeRepository typeRepository;

public List<MiniappServiceType> listAll() {
        return typeRepository.findAllByOrderBySortOrderAscIdAsc();
    }

    public MiniappServiceType create(CreateMiniappServiceTypeDto dto) {
        MiniappServiceType type = MiniappServiceType.builder()
                .name(dto.getName()).sortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0)
                .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now()).build();
        return typeRepository.save(type);
    }

    public MiniappServiceType update(Integer id, UpdateMiniappServiceTypeDto dto) {
        MiniappServiceType type = typeRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Type not found"));
        if (dto.getName() != null) type.setName(dto.getName());
        if (dto.getSortOrder() != null) type.setSortOrder(dto.getSortOrder());
        type.setUpdatedAt(LocalDateTime.now());
        return typeRepository.save(type);
    }

    public void delete(Integer id) {
        if (!typeRepository.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Type not found");
        }
        typeRepository.deleteById(id);
    }

    public void batchSort(BatchSortMiniappServiceTypesDto dto) {
        for (SortOrderItemDto item : dto.getItems()) {
            typeRepository.findById(item.getId()).ifPresent(t -> {
                t.setSortOrder(item.getSortOrder());
                t.setUpdatedAt(LocalDateTime.now());
                typeRepository.save(t);
            });
        }
    }
}
