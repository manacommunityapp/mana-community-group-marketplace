package com.manacommunity.groupmarketplace.service;

import com.manacommunity.groupmarketplace.dto.PackingListResponse;
import com.manacommunity.groupmarketplace.model.GroupBuy;
import com.manacommunity.groupmarketplace.model.GroupBuyParticipant;
import com.manacommunity.groupmarketplace.repository.GroupBuyParticipantRepository;
import com.manacommunity.groupmarketplace.repository.GroupBuyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GroupBuyPackingListService {

    private final GroupBuyRepository groupBuyRepository;
    private final GroupBuyParticipantRepository participantRepository;

    public PackingListResponse generatePackingList(Long communityId, Long groupBuyId) {
        GroupBuy groupBuy = groupBuyRepository.findById(groupBuyId)
                .orElseThrow(() -> new RuntimeException("Group order not found: " + groupBuyId));

        if (!groupBuy.getCommunityId().equals(communityId)) {
            throw new RuntimeException("Group order does not belong to this community");
        }

        List<GroupBuyParticipant> participants = participantRepository.findByGroupBuyId(groupBuyId);

        // 1. Calculate Consolidated Product Totals (e.g. "Rice 5KG": 20 packs)
        Map<String, Integer> consolidatedTotals = new LinkedHashMap<>();
        BigDecimal totalOrderValue = BigDecimal.ZERO;

        for (GroupBuyParticipant p : participants) {
            totalOrderValue = totalOrderValue.add(p.getFinalAmountToPay());
            if (p.getItems() != null) {
                for (var item : p.getItems()) {
                    String key = item.getProductName() + (item.getPackSize() != null ? " (" + item.getPackSize() + ")" : "");
                    consolidatedTotals.put(key, consolidatedTotals.getOrDefault(key, 0) + item.getQuantity());
                }
            }
        }

        // 2. Build Flat-by-Flat Packages sorted by Tower and Flat
        List<PackingListResponse.FlatPackageDto> flatPackages = participants.stream()
                .sorted(Comparator.comparing(GroupBuyParticipant::getTower, Comparator.nullsLast(String::compareTo))
                        .thenComparing(GroupBuyParticipant::getFlatNumber, Comparator.nullsLast(String::compareTo)))
                .map(p -> PackingListResponse.FlatPackageDto.builder()
                        .handoverPackageCode(p.getHandoverPackageCode() != null ? p.getHandoverPackageCode() : "GB" + p.getGroupBuyId() + "-" + p.getFlatNumber())
                        .flatNumber(p.getFlatNumber())
                        .tower(p.getTower())
                        .residentName(p.getUserName())
                        .contactPhone(p.getContactPhone())
                        .items(p.getItems() == null ? Collections.emptyList() : p.getItems().stream()
                                .map(item -> PackingListResponse.PackageItemDto.builder()
                                        .productName(item.getProductName())
                                        .packSize(item.getPackSize())
                                        .quantity(item.getQuantity())
                                        .build())
                                .collect(Collectors.toList()))
                        .build())
                .collect(Collectors.toList());

        return PackingListResponse.builder()
                .groupBuyRef(groupBuy.getGroupBuyRef())
                .title(groupBuy.getTitle())
                .communityName("Mana Community #" + communityId)
                .vendorId(groupBuy.getVendorId())
                .vendorName(groupBuy.getVendorName())
                .deliveryDate(groupBuy.getDeliveryDate())
                .deliveryTimeSlot(groupBuy.getDeliveryTimeSlot())
                .pickupLocation(groupBuy.getPickupLocation())
                .totalParticipants(participants.size())
                .totalOrderValue(totalOrderValue)
                .consolidatedProductTotals(consolidatedTotals)
                .flatPackages(flatPackages)
                .build();
    }
}
