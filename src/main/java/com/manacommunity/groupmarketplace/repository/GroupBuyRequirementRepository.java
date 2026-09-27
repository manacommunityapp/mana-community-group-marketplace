package com.manacommunity.groupmarketplace.repository;

import com.manacommunity.groupmarketplace.enums.RequirementStatus;
import com.manacommunity.groupmarketplace.model.GroupBuyRequirement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GroupBuyRequirementRepository extends JpaRepository<GroupBuyRequirement, Long> {

    Page<GroupBuyRequirement> findByCommunityIdAndStatusOrderByCreatedAtDesc(
            Long communityId, RequirementStatus status, Pageable pageable);

    List<GroupBuyRequirement> findByCommunityIdOrderByInterestedFamiliesCountDesc(Long communityId);
}
