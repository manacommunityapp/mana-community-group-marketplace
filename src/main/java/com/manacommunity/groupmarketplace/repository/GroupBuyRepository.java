package com.manacommunity.groupmarketplace.repository;

import com.manacommunity.groupmarketplace.enums.GroupBuyStatus;
import com.manacommunity.groupmarketplace.model.GroupBuy;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface GroupBuyRepository extends JpaRepository<GroupBuy, Long> {

    Optional<GroupBuy> findByGroupBuyRef(String groupBuyRef);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT g FROM GroupBuy g WHERE g.id = :id")
    Optional<GroupBuy> findByIdWithLock(@Param("id") Long id);

    Page<GroupBuy> findByCommunityIdAndStatusInOrderByCreatedAtDesc(
            Long communityId, List<GroupBuyStatus> statuses, Pageable pageable);

    Page<GroupBuy> findByCommunityIdOrderByCreatedAtDesc(Long communityId, Pageable pageable);

    List<GroupBuy> findByVendorIdOrderByCreatedAtDesc(Long vendorId);

    @Query("SELECT g FROM GroupBuy g WHERE g.status = 'OPEN' AND g.orderCloseAt <= :now")
    List<GroupBuy> findReadyToLockGroupBuys(@Param("now") LocalDateTime now);

    @Query("SELECT COUNT(g) FROM GroupBuy g WHERE g.vendorId = :vendorId AND g.status IN :statuses")
    Long countByVendorAndStatusIn(@Param("vendorId") Long vendorId, @Param("statuses") List<GroupBuyStatus> statuses);
}
