package com.manacommunity.groupmarketplace.service;

import com.manacommunity.groupmarketplace.dto.*;
import com.manacommunity.groupmarketplace.enums.GroupType;
import com.manacommunity.groupmarketplace.enums.OfferStatus;
import com.manacommunity.groupmarketplace.enums.RequirementStatus;
import com.manacommunity.groupmarketplace.model.GroupBuyRequirement;
import com.manacommunity.groupmarketplace.model.GroupBuyVendorOffer;
import com.manacommunity.groupmarketplace.repository.GroupBuyRequirementRepository;
import com.manacommunity.groupmarketplace.repository.GroupBuyVendorOfferRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class GroupBuyDemandService {

    private final GroupBuyRequirementRepository requirementRepository;
    private final GroupBuyVendorOfferRepository offerRepository;
    private final GroupBuyService groupBuyService;

    public Page<DemandResponse> getDemands(Long communityId, RequirementStatus status, Pageable pageable) {
        return requirementRepository.findByCommunityIdAndStatusOrderByCreatedAtDesc(communityId, status, pageable)
                .map(this::toResponse);
    }

    public List<DemandResponse> getTopDemands(Long communityId) {
        return requirementRepository.findByCommunityIdOrderByInterestedFamiliesCountDesc(communityId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public DemandResponse createDemand(Long communityId, Long userId, String userName, CreateDemandRequest request) {
        GroupBuyRequirement req = GroupBuyRequirement.builder()
                .communityId(communityId)
                .createdByUserId(userId)
                .createdByName(userName)
                .productName(request.getProductName())
                .category(request.getCategory())
                .description(request.getDescription())
                .packSize(request.getPackSize())
                .targetUnits(request.getTargetUnits() != null ? request.getTargetUnits() : 50)
                .interestedFamiliesCount(1)
                .preferredDeliveryDate(request.getPreferredDeliveryDate())
                .status(RequirementStatus.OPEN)
                .build();

        return toResponse(requirementRepository.save(req));
    }

    @Transactional
    public DemandResponse expressInterest(Long communityId, Long requirementId) {
        GroupBuyRequirement req = requirementRepository.findById(requirementId)
                .orElseThrow(() -> new RuntimeException("Demand requirement not found: " + requirementId));

        if (!req.getCommunityId().equals(communityId)) {
            throw new RuntimeException("Requirement does not belong to this community");
        }

        req.setInterestedFamiliesCount(req.getInterestedFamiliesCount() + 1);
        return toResponse(requirementRepository.save(req));
    }

    @Transactional
    public VendorOfferResponse submitOffer(Long communityId, Long requirementId, Long vendorId,
                                           String vendorName, VendorOfferRequest request) {
        GroupBuyRequirement req = requirementRepository.findById(requirementId)
                .orElseThrow(() -> new RuntimeException("Demand requirement not found: " + requirementId));

        if (!req.getCommunityId().equals(communityId)) {
            throw new RuntimeException("Requirement does not belong to this community");
        }

        GroupBuyVendorOffer offer = GroupBuyVendorOffer.builder()
                .requirement(req)
                .communityId(communityId)
                .vendorId(vendorId)
                .vendorName(vendorName)
                .offeredUnitPrice(request.getOfferedUnitPrice())
                .minOrderQuantity(request.getMinOrderQuantity() != null ? request.getMinOrderQuantity() : 20)
                .deliveryDate(request.getDeliveryDate())
                .notes(request.getNotes())
                .status(OfferStatus.SUBMITTED)
                .build();

        offer = offerRepository.save(offer);

        req.setStatus(RequirementStatus.OFFERS_RECEIVED);
        requirementRepository.save(req);

        return toOfferResponse(offer);
    }

    /**
     * Accept a vendor offer and convert the resident demand directly into an active Group Buy deal.
     */
    @Transactional
    public GroupBuyResponse acceptOfferAndLaunchGroupBuy(Long communityId, Long requirementId, Long offerId) {
        GroupBuyRequirement req = requirementRepository.findById(requirementId)
                .orElseThrow(() -> new RuntimeException("Requirement not found: " + requirementId));
        GroupBuyVendorOffer offer = offerRepository.findById(offerId)
                .orElseThrow(() -> new RuntimeException("Offer not found: " + offerId));

        if (!req.getCommunityId().equals(communityId) || !offer.getCommunityId().equals(communityId)) {
            throw new RuntimeException("Entities do not belong to this community");
        }

        offer.setStatus(OfferStatus.ACCEPTED);
        offerRepository.save(offer);

        req.setStatus(RequirementStatus.CONVERTED_TO_GROUP_BUY);

        // Build item
        GroupBuyItemDto item = GroupBuyItemDto.builder()
                .productName(req.getProductName())
                .packSize(req.getPackSize())
                .individualPrice(offer.getOfferedUnitPrice().multiply(new java.math.BigDecimal("1.20"))) // estimated 20% higher individual
                .currentGroupPrice(offer.getOfferedUnitPrice())
                .description(req.getDescription())
                .build();

        CreateGroupBuyRequest groupBuyReq = new CreateGroupBuyRequest();
        groupBuyReq.setTitle(req.getProductName() + " - Community Group Order");
        groupBuyReq.setDescription(req.getDescription());
        groupBuyReq.setCategory(req.getCategory());
        groupBuyReq.setVendorId(offer.getVendorId());
        groupBuyReq.setVendorName(offer.getVendorName());
        groupBuyReq.setGroupType(GroupType.RESIDENT_DEMAND);
        groupBuyReq.setMinimumParticipants(offer.getMinOrderQuantity());
        groupBuyReq.setTargetParticipants(req.getTargetUnits());
        groupBuyReq.setDeliveryDate(offer.getDeliveryDate());
        groupBuyReq.setDeliveryTimeSlot("Saturday 8:00 AM - 10:00 AM");
        groupBuyReq.setPickupLocation("Community Clubhouse");
        groupBuyReq.setItems(List.of(item));

        GroupBuyResponse created = groupBuyService.createGroupBuy(communityId, req.getCreatedByUserId(), groupBuyReq);
        req.setConvertedGroupBuyId(created.getId());
        requirementRepository.save(req);

        log.info("Demand {} converted to GroupBuy deal {}", requirementId, created.getGroupBuyRef());
        return created;
    }

    private DemandResponse toResponse(GroupBuyRequirement r) {
        List<VendorOfferResponse> offers = r.getOffers() == null ? Collections.emptyList() : r.getOffers().stream()
                .map(this::toOfferResponse)
                .collect(Collectors.toList());

        return DemandResponse.builder()
                .id(r.getId())
                .communityId(r.getCommunityId())
                .createdByUserId(r.getCreatedByUserId())
                .createdByName(r.getCreatedByName())
                .productName(r.getProductName())
                .category(r.getCategory())
                .description(r.getDescription())
                .packSize(r.getPackSize())
                .targetUnits(r.getTargetUnits())
                .interestedFamiliesCount(r.getInterestedFamiliesCount())
                .preferredDeliveryDate(r.getPreferredDeliveryDate())
                .status(r.getStatus())
                .convertedGroupBuyId(r.getConvertedGroupBuyId())
                .offers(offers)
                .createdAt(r.getCreatedAt())
                .build();
    }

    private VendorOfferResponse toOfferResponse(GroupBuyVendorOffer o) {
        return VendorOfferResponse.builder()
                .id(o.getId())
                .requirementId(o.getRequirement() != null ? o.getRequirement().getId() : null)
                .vendorId(o.getVendorId())
                .vendorName(o.getVendorName())
                .offeredUnitPrice(o.getOfferedUnitPrice())
                .minOrderQuantity(o.getMinOrderQuantity())
                .deliveryDate(o.getDeliveryDate())
                .status(o.getStatus())
                .notes(o.getNotes())
                .createdAt(o.getCreatedAt())
                .build();
    }
}
