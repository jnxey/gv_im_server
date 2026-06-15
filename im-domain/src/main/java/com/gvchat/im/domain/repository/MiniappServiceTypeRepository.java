package com.gvchat.im.domain.repository;

import com.gvchat.im.domain.entity.MiniappServiceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MiniappServiceTypeRepository extends JpaRepository<MiniappServiceType, Integer> {
    java.util.List<MiniappServiceType> findAllByOrderBySortOrderAscIdAsc();
    long countById(Integer id);
}
