package com.manacommunity.groupmarketplace.repository;

import com.manacommunity.groupmarketplace.enums.ParticipantStatus;
import com.manacommunity.groupmarketplace.model.GroupBuyParticipant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GroupBuyParticipantRepository extends JpaRepository<GroupBuyParticipant, Long> {

    Optional<GroupBuyParticipant> findByGroupBuyIdAndUserId(Long groupBuyId, Long userId);

    Optional<GroupBuyParticipant> findByPickupOtp(String pickupOtp);

    Optional<GroupBuyParticipant> findByHandoverPackageCode(String handoverPackageCode);

    List<GroupBuyParticipant> findByGroupBuyId(Long groupBuyId);

    List<GroupBuyParticipant> findByGroupBuyIdAndStatus(Long groupBuyId, ParticipantStatus status);

    List<GroupBuyParticipant> findByCommunityIdAndUserIdOrderByJoinedAtDesc(Long communityId, Long userId);
}
