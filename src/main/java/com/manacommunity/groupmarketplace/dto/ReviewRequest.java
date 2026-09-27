package com.manacommunity.groupmarketplace.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReviewRequest {

    @NotNull
    private Long groupBuyId;

    @NotNull
    @Min(1)
    @Max(5)
    private Integer overallRating;

    @Min(1)
    @Max(5)
    private Integer productQualityRating;

    @Min(1)
    @Max(5)
    private Integer priceRating;

    @Min(1)
    @Max(5)
    private Integer deliveryRating;

    @Min(1)
    @Max(5)
    private Integer packagingRating;

    private String comment;
}
