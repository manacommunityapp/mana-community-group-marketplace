package com.manacommunity.groupmarketplace.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewResponse {
    private Long id;
    private Long groupBuyId;
    private Long communityId;
    private Long userId;
    private String userName;
    private Long vendorId;
    private Integer overallRating;
    private Integer productQualityRating;
    private Integer priceRating;
    private Integer deliveryRating;
    private Integer packagingRating;
    private String comment;
    private LocalDateTime createdAt;
}
