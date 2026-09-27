package com.manacommunity.groupmarketplace.service;

import com.manacommunity.groupmarketplace.dto.*;
import com.manacommunity.groupmarketplace.enums.*;
import com.manacommunity.groupmarketplace.model.*;
import com.manacommunity.groupmarketplace.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class GroupBuyService {

    private final GroupBuyRepository groupBuyRepository;
    private final GroupBuyItemRepository itemRepository;
    private final GroupBuyPriceTierRepository tierRepository;
    private final GroupBuyParticipantRepository participantRepository;
    private final GroupBuyParticipantItemRepository participantItemRepository;
    private final GroupBuyHandoverService handoverService;

    private static final AtomicLong sequence = new AtomicLong(0);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Transactional
    public GroupBuyResponse createGroupBuy(Long communityId, Long userId, CreateGroupBuyRequest request) {
        String ref = "GB-" + LocalDate.now().format(DATE_FORMAT) + "-" + String.format("%06d", sequence.incrementAndGet());

        GroupBuy groupBuy = GroupBuy.builder()
                .groupBuyRef(ref)
                .communityId(communityId)
                .createdByUserId(userId)
                .vendorId(request.getVendorId())
                .vendorName(request.getVendorName())
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .groupType(request.getGroupType() != null ? request.getGroupType() : GroupType.VENDOR_OFFER)
                .status(GroupBuyStatus.OPEN)
                .minimumParticipants(request.getMinimumParticipants() != null ? request.getMinimumParticipants() : 5)
                .targetParticipants(request.getTargetParticipants() != null ? request.getTargetParticipants() : 20)
                .currentParticipants(0)
                .currentTotalUnits(0)
                .pricingModel(request.getPricingModel() != null ? request.getPricingModel() : PricingModel.TIERED_BY_FAMILIES)
                .targetFallbackRule(request.getTargetFallbackRule() != null ? request.getTargetFallbackRule() : TargetFallbackRule.CONTINUE_AT_LOWER_TIER)
                .orderOpenAt(request.getOrderOpenAt() != null ? request.getOrderOpenAt() : LocalDateTime.now())
                .orderCloseAt(request.getOrderCloseAt() != null ? request.getOrderCloseAt() : LocalDateTime.now().plusDays(2))
                .paymentDeadline(request.getPaymentDeadline() != null ? request.getPaymentDeadline() : LocalDateTime.now().plusDays(3))
                .deliveryDate(request.getDeliveryDate() != null ? request.getDeliveryDate() : LocalDate.now().plusDays(4))
                .deliveryTimeSlot(request.getDeliveryTimeSlot() != null ? request.getDeliveryTimeSlot() : "Saturday 8:00 AM - 10:00 AM")
                .pickupLocation(request.getPickupLocation() != null ? request.getPickupLocation() : "Community Clubhouse")
                .deliveryType(request.getDeliveryType() != null ? request.getDeliveryType() : DeliveryType.COMMUNITY_PICKUP)
                .doorstepDeliveryFee(request.getDoorstepDeliveryFee() != null ? request.getDoorstepDeliveryFee() : BigDecimal.ZERO)
                .isRecurring(Boolean.TRUE.equals(request.getIsRecurring()))
                .recurrencePattern(request.getRecurrencePattern())
                .build();

        groupBuy = groupBuyRepository.save(groupBuy);

        // Save Items and Tiers
        for (GroupBuyItemDto itemDto : request.getItems()) {
            GroupBuyItem item = GroupBuyItem.builder()
                    .groupBuy(groupBuy)
                    .communityId(communityId)
                    .productName(itemDto.getProductName())
                    .unit(itemDto.getUnit())
                    .packSize(itemDto.getPackSize())
                    .individualPrice(itemDto.getIndividualPrice())
                    .currentGroupPrice(itemDto.getCurrentGroupPrice() != null ? itemDto.getCurrentGroupPrice() : itemDto.getIndividualPrice())
                    .skuCode(itemDto.getSkuCode())
                    .imageUrl(itemDto.getImageUrl())
                    .description(itemDto.getDescription())
                    .maxQtyPerFamily(itemDto.getMaxQtyPerFamily() != null ? itemDto.getMaxQtyPerFamily() : 10)
                    .build();
            item = itemRepository.save(item);

            if (itemDto.getTiers() != null) {
                for (PriceTierDto tierDto : itemDto.getTiers()) {
                    GroupBuyPriceTier tier = GroupBuyPriceTier.builder()
                            .groupBuy(groupBuy)
                            .groupBuyItem(item)
                            .communityId(communityId)
                            .minParticipants(tierDto.getMinParticipants())
                            .maxParticipants(tierDto.getMaxParticipants())
                            .minQuantity(tierDto.getMinQuantity())
                            .maxQuantity(tierDto.getMaxQuantity())
                            .tierPrice(tierDto.getTierPrice())
                            .discountPercentage(tierDto.getDiscountPercentage())
                            .tierLabel(tierDto.getTierLabel())
                            .isUnlocked(false)
                            .build();
                    tierRepository.save(tier);
                }
            }
        }

        log.info("Created GroupBuy campaign {} for community {}", ref, communityId);
        return toResponse(groupBuy);
    }

    /**
     * Join a group buy with pessimistic locking to prevent race conditions.
     * Automatically recalculates unlocked tiers and updates prices for all participants.
     */
    @Transactional
    public ParticipantResponse joinGroupBuy(Long communityId, Long userId, String userName,
                                            Long groupBuyId, JoinGroupBuyRequest request) {
        GroupBuy groupBuy = groupBuyRepository.findByIdWithLock(groupBuyId)
                .orElseThrow(() -> new RuntimeException("Group order not found: " + groupBuyId));

        if (!groupBuy.getCommunityId().equals(communityId)) {
            throw new RuntimeException("Group order does not belong to this community");
        }
        if (groupBuy.getStatus() != GroupBuyStatus.OPEN && groupBuy.getStatus() != GroupBuyStatus.TARGET_REACHED) {
            throw new RuntimeException("Group order is not open for joining (Status: " + groupBuy.getStatus() + ")");
        }

        // Check if user already joined
        GroupBuyParticipant participant = participantRepository.findByGroupBuyIdAndUserId(groupBuyId, userId)
                .orElseGet(() -> GroupBuyParticipant.builder()
                        .groupBuyId(groupBuyId)
                        .communityId(communityId)
                        .userId(userId)
                        .userName(userName)
                        .flatNumber(request.getFlatNumber())
                        .tower(request.getTower())
                        .contactPhone(request.getContactPhone())
                        .status(ParticipantStatus.JOINED)
                        .build());

        participant = participantRepository.save(participant);

        // Clear existing items if re-joining
        if (participant.getItems() != null && !participant.getItems().isEmpty()) {
            participantItemRepository.deleteAll(participant.getItems());
        }

        List<GroupBuyParticipantItem> participantItems = new ArrayList<>();
        int additionalUnits = 0;
        BigDecimal totalOriginal = BigDecimal.ZERO;

        for (JoinGroupBuyRequest.ItemSelection sel : request.getItems()) {
            GroupBuyItem item = itemRepository.findById(sel.getGroupBuyItemId())
                    .orElseThrow(() -> new RuntimeException("Item not found: " + sel.getGroupBuyItemId()));

            BigDecimal itemTotal = item.getIndividualPrice().multiply(BigDecimal.valueOf(sel.getQuantity()));
            totalOriginal = totalOriginal.add(itemTotal);
            additionalUnits += sel.getQuantity();

            GroupBuyParticipantItem pItem = GroupBuyParticipantItem.builder()
                    .participant(participant)
                    .groupBuyItemId(item.getId())
                    .productName(item.getProductName())
                    .packSize(item.getPackSize())
                    .quantity(sel.getQuantity())
                    .originalUnitPrice(item.getIndividualPrice())
                    .lockedUnitPrice(item.getCurrentGroupPrice())
                    .totalPrice(item.getCurrentGroupPrice().multiply(BigDecimal.valueOf(sel.getQuantity())))
                    .build();

            participantItems.add(participantItemRepository.save(pItem));
        }

        participant.setItems(participantItems);
        participant.setTotalOriginalAmount(totalOriginal);

        // Update GroupBuy participant & unit counts
        long participantCount = participantRepository.findByGroupBuyId(groupBuyId).size();
        groupBuy.setCurrentParticipants((int) participantCount);
        groupBuy.setCurrentTotalUnits(groupBuy.getCurrentTotalUnits() + additionalUnits);

        // Check if target reached
        if (groupBuy.getCurrentParticipants() >= groupBuy.getTargetParticipants()) {
            groupBuy.setStatus(GroupBuyStatus.TARGET_REACHED);
        }

        // Recalculate dynamic price tiers for all items
        recalculateTiersAndParticipantAmounts(groupBuy);

        groupBuyRepository.save(groupBuy);
        participant = participantRepository.save(participant);

        log.info("User {} joined GroupBuy {}. Participants: {}", userId, groupBuy.getGroupBuyRef(), groupBuy.getCurrentParticipants());
        return toParticipantResponse(participant);
    }

    /**
     * Leave a group buy before price lock.
     */
    @Transactional
    public void leaveGroupBuy(Long communityId, Long userId, Long groupBuyId) {
        GroupBuy groupBuy = groupBuyRepository.findByIdWithLock(groupBuyId)
                .orElseThrow(() -> new RuntimeException("Group order not found: " + groupBuyId));

        if (!groupBuy.getCommunityId().equals(communityId)) {
            throw new RuntimeException("Group order does not belong to this community");
        }
        if (groupBuy.getStatus() != GroupBuyStatus.OPEN && groupBuy.getStatus() != GroupBuyStatus.TARGET_REACHED) {
            throw new RuntimeException("Cannot leave group order once price is locked or processing");
        }

        GroupBuyParticipant participant = participantRepository.findByGroupBuyIdAndUserId(groupBuyId, userId)
                .orElseThrow(() -> new RuntimeException("You have not joined this group order"));

        participantRepository.delete(participant);

        // Update counts and tiers
        long participantCount = participantRepository.findByGroupBuyId(groupBuyId).size();
        groupBuy.setCurrentParticipants((int) participantCount);
        if (groupBuy.getCurrentParticipants() < groupBuy.getTargetParticipants() && groupBuy.getStatus() == GroupBuyStatus.TARGET_REACHED) {
            groupBuy.setStatus(GroupBuyStatus.OPEN);
        }

        recalculateTiersAndParticipantAmounts(groupBuy);
        groupBuyRepository.save(groupBuy);

        log.info("User {} left GroupBuy {}. Remaining participants: {}", userId, groupBuy.getGroupBuyRef(), participantCount);
    }

    /**
     * Lock price at order close deadline and generate payment requests & pickup credentials.
     */
    @Transactional
    public GroupBuyResponse lockPriceAndOpenPayment(Long communityId, Long groupBuyId) {
        GroupBuy groupBuy = groupBuyRepository.findByIdWithLock(groupBuyId)
                .orElseThrow(() -> new RuntimeException("Group order not found: " + groupBuyId));

        if (!groupBuy.getCommunityId().equals(communityId)) {
            throw new RuntimeException("Group order does not belong to this community");
        }

        // Handle target fallback rules
        if (groupBuy.getCurrentParticipants() < groupBuy.getMinimumParticipants()) {
            if (groupBuy.getTargetFallbackRule() == TargetFallbackRule.CANCEL_IF_UNREACHED) {
                groupBuy.setStatus(GroupBuyStatus.CANCELLED);
                groupBuyRepository.save(groupBuy);
                log.warn("GroupBuy {} cancelled due to insufficient participants ({}/{})",
                        groupBuy.getGroupBuyRef(), groupBuy.getCurrentParticipants(), groupBuy.getMinimumParticipants());
                return toResponse(groupBuy);
            }
        }

        groupBuy.setStatus(GroupBuyStatus.PAYMENT_OPEN);
        recalculateTiersAndParticipantAmounts(groupBuy);
        groupBuyRepository.save(groupBuy);

        // Generate pickup credentials (OTP and QR) for participants
        List<GroupBuyParticipant> participants = participantRepository.findByGroupBuyId(groupBuyId);
        for (GroupBuyParticipant p : participants) {
            p.setStatus(ParticipantStatus.PAYMENT_PENDING);
            handoverService.generatePickupCredentials(p);
            participantRepository.save(p);
        }

        log.info("GroupBuy {} price locked and payment opened for {} participants",
                groupBuy.getGroupBuyRef(), participants.size());
        return toResponse(groupBuy);
    }

    /**
     * Update order fulfillment status (Vendor / Admin).
     */
    @Transactional
    public GroupBuyResponse updateStatus(Long communityId, Long groupBuyId, GroupBuyStatus newStatus) {
        GroupBuy groupBuy = groupBuyRepository.findById(groupBuyId)
                .orElseThrow(() -> new RuntimeException("Group order not found: " + groupBuyId));

        if (!groupBuy.getCommunityId().equals(communityId)) {
            throw new RuntimeException("Group order does not belong to this community");
        }

        groupBuy.setStatus(newStatus);
        groupBuy = groupBuyRepository.save(groupBuy);

        log.info("GroupBuy {} status updated to {}", groupBuy.getGroupBuyRef(), newStatus);
        return toResponse(groupBuy);
    }

    public Page<GroupBuyResponse> getActiveDeals(Long communityId, Pageable pageable) {
        List<GroupBuyStatus> activeStatuses = List.of(
                GroupBuyStatus.OPEN, GroupBuyStatus.TARGET_REACHED,
                GroupBuyStatus.PRICE_LOCKED, GroupBuyStatus.PAYMENT_OPEN,
                GroupBuyStatus.ORDER_CONFIRMED, GroupBuyStatus.VENDOR_PREPARING,
                GroupBuyStatus.READY_FOR_DELIVERY, GroupBuyStatus.PICKUP_OPEN
        );
        return groupBuyRepository.findByCommunityIdAndStatusInOrderByCreatedAtDesc(communityId, activeStatuses, pageable)
                .map(this::toResponse);
    }

    public GroupBuyDetailResponse getDealDetail(Long communityId, Long userId, Long groupBuyId) {
        GroupBuy groupBuy = groupBuyRepository.findById(groupBuyId)
                .orElseThrow(() -> new RuntimeException("Group order not found: " + groupBuyId));

        if (!groupBuy.getCommunityId().equals(communityId)) {
            throw new RuntimeException("Group order does not belong to this community");
        }

        List<PriceTierDto> tiers = tierRepository.findByGroupBuyIdOrderByMinParticipantsAsc(groupBuyId).stream()
                .map(this::toTierDto)
                .collect(Collectors.toList());

        ParticipantResponse myParticipation = participantRepository.findByGroupBuyIdAndUserId(groupBuyId, userId)
                .map(this::toParticipantResponse)
                .orElse(null);

        // Find next tier target
        Integer toNext = null;
        String nextLabel = null;
        for (PriceTierDto t : tiers) {
            if (t.getMinParticipants() != null && t.getMinParticipants() > groupBuy.getCurrentParticipants()) {
                toNext = t.getMinParticipants() - groupBuy.getCurrentParticipants();
                nextLabel = t.getTierLabel() != null ? t.getTierLabel() : t.getMinParticipants() + "+ families";
                break;
            }
        }

        return GroupBuyDetailResponse.builder()
                .deal(toResponse(groupBuy))
                .tiers(tiers)
                .myParticipation(myParticipation)
                .participantsToNextTier(toNext)
                .nextTierLabel(nextLabel)
                .build();
    }

    public ParticipantResponse getMyOrder(Long communityId, Long userId, Long groupBuyId) {
        GroupBuyParticipant p = participantRepository.findByGroupBuyIdAndUserId(groupBuyId, userId)
                .orElseThrow(() -> new RuntimeException("You have not joined this group order"));
        if (!p.getCommunityId().equals(communityId)) {
            throw new RuntimeException("Order belongs to a different community");
        }
        return toParticipantResponse(p);
    }

    public List<GroupBuyResponse> getVendorOrders(Long vendorId) {
        return groupBuyRepository.findByVendorIdOrderByCreatedAtDesc(vendorId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private void recalculateTiersAndParticipantAmounts(GroupBuy groupBuy) {
        int participants = groupBuy.getCurrentParticipants();
        List<GroupBuyItem> items = itemRepository.findByGroupBuyId(groupBuy.getId());

        BigDecimal totalSavings = BigDecimal.ZERO;

        for (GroupBuyItem item : items) {
            List<GroupBuyPriceTier> itemTiers = tierRepository.findByGroupBuyItemIdOrderByMinParticipantsAsc(item.getId());
            BigDecimal unlockedPrice = item.getIndividualPrice();

            for (GroupBuyPriceTier tier : itemTiers) {
                if (tier.getMinParticipants() != null && participants >= tier.getMinParticipants()) {
                    tier.setIsUnlocked(true);
                    unlockedPrice = tier.getTierPrice();
                } else {
                    tier.setIsUnlocked(false);
                }
                tierRepository.save(tier);
            }
            item.setCurrentGroupPrice(unlockedPrice);
            itemRepository.save(item);
        }

        // Recalculate each participant's final payable amount
        List<GroupBuyParticipant> allParticipants = participantRepository.findByGroupBuyId(groupBuy.getId());
        for (GroupBuyParticipant p : allParticipants) {
            BigDecimal finalPayable = BigDecimal.ZERO;
            if (p.getItems() != null) {
                for (GroupBuyParticipantItem pItem : p.getItems()) {
                    GroupBuyItem matched = items.stream().filter(i -> i.getId().equals(pItem.getGroupBuyItemId())).findFirst().orElse(null);
                    BigDecimal unitPrice = matched != null ? matched.getCurrentGroupPrice() : pItem.getOriginalUnitPrice();
                    pItem.setLockedUnitPrice(unitPrice);
                    pItem.setTotalPrice(unitPrice.multiply(BigDecimal.valueOf(pItem.getQuantity())));
                    participantItemRepository.save(pItem);

                    finalPayable = finalPayable.add(pItem.getTotalPrice());
                }
            }
            p.setDiscountAmount(p.getTotalOriginalAmount().subtract(finalPayable));
            p.setFinalAmountToPay(finalPayable);
            totalSavings = totalSavings.add(p.getDiscountAmount());
            participantRepository.save(p);
        }

        groupBuy.setTotalGroupSavings(totalSavings);
    }

    public GroupBuyResponse toResponse(GroupBuy g) {
        List<GroupBuyItemDto> itemDtos = itemRepository.findByGroupBuyId(g.getId()).stream()
                .map(i -> GroupBuyItemDto.builder()
                        .id(i.getId())
                        .productName(i.getProductName())
                        .unit(i.getUnit())
                        .packSize(i.getPackSize())
                        .individualPrice(i.getIndividualPrice())
                        .currentGroupPrice(i.getCurrentGroupPrice())
                        .skuCode(i.getSkuCode())
                        .imageUrl(i.getImageUrl())
                        .description(i.getDescription())
                        .maxQtyPerFamily(i.getMaxQtyPerFamily())
                        .totalUnitsOrdered(i.getTotalUnitsOrdered())
                        .build())
                .collect(Collectors.toList());

        return GroupBuyResponse.builder()
                .id(g.getId())
                .groupBuyRef(g.getGroupBuyRef())
                .communityId(g.getCommunityId())
                .vendorId(g.getVendorId())
                .vendorName(g.getVendorName())
                .title(g.getTitle())
                .description(g.getDescription())
                .category(g.getCategory())
                .groupType(g.getGroupType())
                .status(g.getStatus())
                .minimumParticipants(g.getMinimumParticipants())
                .targetParticipants(g.getTargetParticipants())
                .currentParticipants(g.getCurrentParticipants())
                .currentTotalUnits(g.getCurrentTotalUnits())
                .pricingModel(g.getPricingModel())
                .orderOpenAt(g.getOrderOpenAt())
                .orderCloseAt(g.getOrderCloseAt())
                .paymentDeadline(g.getPaymentDeadline())
                .deliveryDate(g.getDeliveryDate())
                .deliveryTimeSlot(g.getDeliveryTimeSlot())
                .pickupLocation(g.getPickupLocation())
                .deliveryType(g.getDeliveryType())
                .doorstepDeliveryFee(g.getDoorstepDeliveryFee())
                .totalGroupSavings(g.getTotalGroupSavings())
                .isRecurring(g.getIsRecurring())
                .recurrencePattern(g.getRecurrencePattern())
                .items(itemDtos)
                .createdAt(g.getCreatedAt())
                .build();
    }

    private PriceTierDto toTierDto(GroupBuyPriceTier t) {
        return PriceTierDto.builder()
                .id(t.getId())
                .groupBuyItemId(t.getGroupBuyItem() != null ? t.getGroupBuyItem().getId() : null)
                .minParticipants(t.getMinParticipants())
                .maxParticipants(t.getMaxParticipants())
                .minQuantity(t.getMinQuantity())
                .maxQuantity(t.getMaxQuantity())
                .tierPrice(t.getTierPrice())
                .discountPercentage(t.getDiscountPercentage())
                .tierLabel(t.getTierLabel())
                .isUnlocked(t.getIsUnlocked())
                .build();
    }

    public ParticipantResponse toParticipantResponse(GroupBuyParticipant p) {
        List<ParticipantResponse.ParticipantItemDto> items = p.getItems() == null ? Collections.emptyList() : p.getItems().stream()
                .map(i -> ParticipantResponse.ParticipantItemDto.builder()
                        .groupBuyItemId(i.getGroupBuyItemId())
                        .productName(i.getProductName())
                        .packSize(i.getPackSize())
                        .quantity(i.getQuantity())
                        .unitPrice(i.getLockedUnitPrice())
                        .totalPrice(i.getTotalPrice())
                        .build())
                .collect(Collectors.toList());

        return ParticipantResponse.builder()
                .id(p.getId())
                .groupBuyId(p.getGroupBuyId())
                .communityId(p.getCommunityId())
                .userId(p.getUserId())
                .userName(p.getUserName())
                .flatNumber(p.getFlatNumber())
                .tower(p.getTower())
                .status(p.getStatus())
                .totalOriginalAmount(p.getTotalOriginalAmount())
                .discountAmount(p.getDiscountAmount())
                .finalAmountToPay(p.getFinalAmountToPay())
                .pickupOtp(p.getPickupOtp())
                .pickupQrCodeBase64(p.getPickupQrCodeBase64())
                .handoverPackageCode(p.getHandoverPackageCode())
                .joinedAt(p.getJoinedAt())
                .paidAt(p.getPaidAt())
                .collectedAt(p.getCollectedAt())
                .items(items)
                .build();
    }
}
