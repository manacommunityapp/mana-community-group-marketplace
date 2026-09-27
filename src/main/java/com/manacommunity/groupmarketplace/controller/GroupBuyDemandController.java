package com.manacommunity.groupmarketplace.controller;

import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.groupmarketplace.dto.*;
import com.manacommunity.groupmarketplace.enums.RequirementStatus;
import com.manacommunity.groupmarketplace.service.GroupBuyDemandService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/group-buy/demands")
@RequiredArgsConstructor
public class GroupBuyDemandController {

    private final GroupBuyDemandService demandService;

    /**
     * GET /api/group-buy/demands
     * Community demand board (aggregated needs).
     */
    @GetMapping
    public ResponseEntity<Page<DemandResponse>> getDemands(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) RequirementStatus status,
            @PageableDefault(size = 20) Pageable pageable) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(demandService.getDemands(communityId, status != null ? status : RequirementStatus.OPEN, pageable));
    }

    /**
     * GET /api/group-buy/demands/top
     * Top demanded products in the community by interested family count.
     */
    @GetMapping("/top")
    public ResponseEntity<List<DemandResponse>> getTopDemands(
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(demandService.getTopDemands(communityId));
    }

    /**
     * POST /api/group-buy/demands
     * Create a new demand requirement (Resident / Community).
     */
    @PostMapping
    public ResponseEntity<DemandResponse> createDemand(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateDemandRequest request) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(demandService.createDemand(
                communityId,
                principal.getId(),
                principal.getAppUser().getFullName(),
                request
        ));
    }

    /**
     * POST /api/group-buy/demands/{id}/interest
     * Resident expresses interest in an existing demand (increments count).
     */
    @PostMapping("/{id}/interest")
    public ResponseEntity<DemandResponse> expressInterest(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(demandService.expressInterest(communityId, id));
    }

    /**
     * POST /api/group-buy/demands/{id}/offers
     * Vendor submits a bulk quotation/bid against a community demand.
     */
    @PostMapping("/{id}/offers")
    @PreAuthorize("hasAnyRole('VENDOR', 'ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<VendorOfferResponse> submitOffer(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody VendorOfferRequest request) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(demandService.submitOffer(
                communityId,
                id,
                principal.getId(),
                principal.getAppUser().getFullName(),
                request
        ));
    }

    /**
     * POST /api/group-buy/demands/{id}/offers/{offerId}/accept
     * Community Organizer / Admin accepts vendor offer and converts it to active Group Buy deal.
     */
    @PostMapping("/{id}/offers/{offerId}/accept")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<GroupBuyResponse> acceptOfferAndLaunchGroupBuy(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @PathVariable Long offerId) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(demandService.acceptOfferAndLaunchGroupBuy(communityId, id, offerId));
    }
}
