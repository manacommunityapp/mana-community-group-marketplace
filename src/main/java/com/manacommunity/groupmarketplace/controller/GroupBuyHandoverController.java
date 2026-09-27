package com.manacommunity.groupmarketplace.controller;

import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.groupmarketplace.dto.HandoverResponse;
import com.manacommunity.groupmarketplace.dto.HandoverVerifyRequest;
import com.manacommunity.groupmarketplace.service.GroupBuyHandoverService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/group-buy/handover")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SECURITY_GUARD', 'ADMIN', 'SUPER_ADMIN')")
public class GroupBuyHandoverController {

    private final GroupBuyHandoverService handoverService;

    /**
     * POST /api/group-buy/handover/verify
     * Security guard or clubhouse volunteer verifies 6-digit OTP or scanned QR package code.
     */
    @PostMapping("/verify")
    public ResponseEntity<HandoverResponse> verifyAndHandover(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody HandoverVerifyRequest request) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(handoverService.verifyAndHandover(communityId, principal.getId(), request));
    }
}
