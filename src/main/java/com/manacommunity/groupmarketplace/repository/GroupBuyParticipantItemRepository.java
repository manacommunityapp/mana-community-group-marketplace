package com.manacommunity.groupmarketplace.repository;

import com.manacommunity.groupmarketplace.model.GroupBuyParticipantItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GroupBuyParticipantItemRepository extends JpaRepository<GroupBuyParticipantItem, Long> {

    List<GroupBuyParticipantItem> findByParticipantId(Long participantId);
}
