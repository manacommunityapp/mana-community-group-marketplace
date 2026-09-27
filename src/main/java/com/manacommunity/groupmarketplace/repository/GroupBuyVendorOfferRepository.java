package com.manacommunity.groupmarketplace.repository;

import com.manacommunity.groupmarketplace.model.GroupBuyVendorOffer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GroupBuyVendorOfferRepository extends JpaRepository<GroupBuyVendorOffer, Long> {

    List<GroupBuyVendorOffer> findByRequirementIdOrderByOfferedUnitPriceAsc(Long requirementId);

    List<GroupBuyVendorOffer> findByVendorIdOrderByCreatedAtDesc(Long vendorId);
}
