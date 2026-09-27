package com.manacommunity.groupmarketplace.repository;

import com.manacommunity.groupmarketplace.model.GroupBuyReview;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GroupBuyReviewRepository extends JpaRepository<GroupBuyReview, Long> {

    List<GroupBuyReview> findByGroupBuyId(Long groupBuyId);

    Page<GroupBuyReview> findByVendorIdOrderByCreatedAtDesc(Long vendorId, Pageable pageable);
}
