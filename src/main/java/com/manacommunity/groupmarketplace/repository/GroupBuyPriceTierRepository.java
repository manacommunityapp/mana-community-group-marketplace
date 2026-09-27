package com.manacommunity.groupmarketplace.repository;

import com.manacommunity.groupmarketplace.model.GroupBuyPriceTier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GroupBuyPriceTierRepository extends JpaRepository<GroupBuyPriceTier, Long> {

    List<GroupBuyPriceTier> findByGroupBuyIdOrderByMinParticipantsAsc(Long groupBuyId);

    List<GroupBuyPriceTier> findByGroupBuyItemIdOrderByMinParticipantsAsc(Long groupBuyItemId);
}
