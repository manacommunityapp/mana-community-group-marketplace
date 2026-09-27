package com.manacommunity.groupmarketplace.repository;

import com.manacommunity.groupmarketplace.model.GroupBuyItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GroupBuyItemRepository extends JpaRepository<GroupBuyItem, Long> {

    List<GroupBuyItem> findByGroupBuyId(Long groupBuyId);
}
