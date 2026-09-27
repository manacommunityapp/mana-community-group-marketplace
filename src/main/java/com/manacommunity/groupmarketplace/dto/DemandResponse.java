package com.manacommunity.groupmarketplace.dto;

import com.manacommunity.groupmarketplace.enums.RequirementStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DemandResponse {
    private Long id;
    private Long communityId;
    private Long createdByUserId;
    private String createdByName;
    private String productName;
    private String category;
    private String description;
    private String packSize;
    private Integer targetUnits;
    private Integer interestedFamiliesCount;
    private LocalDate preferredDeliveryDate;
    private RequirementStatus status;
    private Long convertedGroupBuyId;
    private List<VendorOfferResponse> offers;
    private LocalDateTime createdAt;
}
