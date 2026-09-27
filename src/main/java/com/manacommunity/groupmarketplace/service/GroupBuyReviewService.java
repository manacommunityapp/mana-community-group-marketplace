package com.manacommunity.groupmarketplace.service;

import com.manacommunity.groupmarketplace.dto.ReviewRequest;
import com.manacommunity.groupmarketplace.dto.ReviewResponse;
import com.manacommunity.groupmarketplace.model.GroupBuy;
import com.manacommunity.groupmarketplace.model.GroupBuyReview;
import com.manacommunity.groupmarketplace.repository.GroupBuyRepository;
import com.manacommunity.groupmarketplace.repository.GroupBuyReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GroupBuyReviewService {

    private final GroupBuyReviewRepository reviewRepository;
    private final GroupBuyRepository groupBuyRepository;

    @Transactional
    public ReviewResponse submitReview(Long communityId, Long userId, String userName, ReviewRequest request) {
        GroupBuy groupBuy = groupBuyRepository.findById(request.getGroupBuyId())
                .orElseThrow(() -> new RuntimeException("Group order not found: " + request.getGroupBuyId()));

        if (!groupBuy.getCommunityId().equals(communityId)) {
            throw new RuntimeException("Group order does not belong to this community");
        }

        GroupBuyReview review = GroupBuyReview.builder()
                .groupBuyId(request.getGroupBuyId())
                .communityId(communityId)
                .userId(userId)
                .userName(userName)
                .vendorId(groupBuy.getVendorId())
                .overallRating(request.getOverallRating())
                .productQualityRating(request.getProductQualityRating())
                .priceRating(request.getPriceRating())
                .deliveryRating(request.getDeliveryRating())
                .packagingRating(request.getPackagingRating())
                .comment(request.getComment())
                .build();

        return toResponse(reviewRepository.save(review));
    }

    public List<ReviewResponse> getGroupBuyReviews(Long groupBuyId) {
        return reviewRepository.findByGroupBuyId(groupBuyId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public Page<ReviewResponse> getVendorReviews(Long vendorId, Pageable pageable) {
        return reviewRepository.findByVendorIdOrderByCreatedAtDesc(vendorId, pageable)
                .map(this::toResponse);
    }

    private ReviewResponse toResponse(GroupBuyReview r) {
        return ReviewResponse.builder()
                .id(r.getId())
                .groupBuyId(r.getGroupBuyId())
                .communityId(r.getCommunityId())
                .userId(r.getUserId())
                .userName(r.getUserName())
                .vendorId(r.getVendorId())
                .overallRating(r.getOverallRating())
                .productQualityRating(r.getProductQualityRating())
                .priceRating(r.getPriceRating())
                .deliveryRating(r.getDeliveryRating())
                .packagingRating(r.getPackagingRating())
                .comment(r.getComment())
                .createdAt(r.getCreatedAt())
                .build();
    }
}
