package com.manacommunity.groupmarketplace.controller;

import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.groupmarketplace.dto.*;
import com.manacommunity.groupmarketplace.service.GroupBuyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/group-buy")
@RequiredArgsConstructor
public class GroupBuyController {

    private final GroupBuyService groupBuyService;

    /**
     * GET /api/group-buy/deals
     * List all active group deals in the community.
     */
    @GetMapping("/deals")
    public ResponseEntity<Page<GroupBuyResponse>> getActiveDeals(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(groupBuyService.getActiveDeals(communityId, pageable));
    }

    /**
     * GET /api/group-buy/{id}
     * Get deal detail, current unlocked price, and user's participation status.
     */
    @GetMapping("/{id}")
    public ResponseEntity<GroupBuyDetailResponse> getDealDetail(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(groupBuyService.getDealDetail(communityId, principal.getId(), id));
    }

    /**
     * POST /api/group-buy/{id}/join
     * Join group order with multi-item quantities. Atomic tier update.
     */
    @PostMapping("/{id}/join")
    public ResponseEntity<ParticipantResponse> joinGroupBuy(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody JoinGroupBuyRequest request) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(groupBuyService.joinGroupBuy(
                communityId,
                principal.getId(),
                principal.getAppUser().getFullName(),
                id,
                request
        ));
    }

    /**
     * POST /api/group-buy/{id}/leave
     * Leave group order before price lock.
     */
    @PostMapping("/{id}/leave")
    public ResponseEntity<Void> leaveGroupBuy(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        groupBuyService.leaveGroupBuy(communityId, principal.getId(), id);
        return ResponseEntity.noContent().build();
    }

    /**
     * GET /api/group-buy/{id}/my-order
     * View personal group order status, OTP & QR code.
     */
    @GetMapping("/{id}/my-order")
    public ResponseEntity<ParticipantResponse> getMyOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(groupBuyService.getMyOrder(communityId, principal.getId(), id));
    }

    /**
     * POST /api/group-buy
     * Create a new group buy offer / deal (Organizer / Vendor / Admin).
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('VENDOR', 'ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<GroupBuyResponse> createGroupBuy(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateGroupBuyRequest request) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(groupBuyService.createGroupBuy(communityId, principal.getId(), request));
    }

    /**
     * POST /api/group-buy/{id}/lock
     * Lock price at deal close deadline and trigger payment requests (Organizer / Admin).
     */
    @PostMapping("/{id}/lock")
    @PreAuthorize("hasAnyRole('VENDOR', 'ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<GroupBuyResponse> lockPrice(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(groupBuyService.lockPriceAndOpenPayment(communityId, id));
    }
}
