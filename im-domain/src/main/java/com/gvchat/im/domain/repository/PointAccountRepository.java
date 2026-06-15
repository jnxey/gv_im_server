package com.gvchat.im.domain.repository;

import com.gvchat.im.domain.entity.PointAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PointAccountRepository extends JpaRepository<PointAccount, Long> {
    java.util.Optional<PointAccount> findByUserId(Long userId);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("SELECT p FROM PointAccount p WHERE p.userId = :userId")
    java.util.Optional<PointAccount> findByUserIdForUpdate(@org.springframework.data.repository.query.Param("userId") Long userId);
}
