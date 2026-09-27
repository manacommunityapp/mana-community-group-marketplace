package com.manacommunity.groupmarketplace.controller;

import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.groupmarketplace.dto.ReviewRequest;
import com.manacommunity.groupmarketplace.dto.ReviewResponse;
import com.manacommunity.groupmarketplace.service.GroupBuyReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/group-buy/reviews")
@RequiredArgsConstructor
public class GroupBuyReviewController {

    private final GroupBuyReviewService reviewService;

    /**
     * POST /api/group-buy/reviews
     * Submit a 5-dimension review for a completed group order.
     */
    @PostMapping
    public ResponseEntity<ReviewResponse> submitReview(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ReviewRequest request) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(reviewService.submitReview(
                communityId,
                principal.getId(),
                principal.getAppUser().getFullName(),
                request
        ));
    }

    /**
     * GET /api/group-buy/reviews/deal/{groupBuyId}
     * Get reviews for a specific group buy campaign.
     */
    @GetMapping("/deal/{groupBuyId}")
    public ResponseEntity<List<ReviewResponse>> getGroupBuyReviews(
            @PathVariable Long groupBuyId) {
        return ResponseEntity.ok(reviewService.getGroupBuyReviews(groupBuyId));
    }

    /**
     * GET /api/group-buy/reviews/vendor/{vendorId}
     * Get paginated reviews for a vendor.
     */
    @GetMapping("/vendor/{vendorId}")
    public ResponseEntity<Page<ReviewResponse>> getVendorReviews(
            @PathVariable Long vendorId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(reviewService.getVendorReviews(vendorId, pageable));
    }
}
