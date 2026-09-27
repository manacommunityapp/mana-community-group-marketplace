package com.manacommunity.groupmarketplace.dto;

import com.manacommunity.groupmarketplace.enums.DeliveryType;
import com.manacommunity.groupmarketplace.enums.GroupBuyStatus;
import com.manacommunity.groupmarketplace.enums.GroupType;
import com.manacommunity.groupmarketplace.enums.PricingModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupBuyResponse {
    private Long id;
    private String groupBuyRef;
    private Long communityId;
    private Long vendorId;
    private String vendorName;
    private String title;
    private String description;
    private String category;
    private GroupType groupType;
    private GroupBuyStatus status;
    private Integer minimumParticipants;
    private Integer targetParticipants;
    private Integer currentParticipants;
    private Integer currentTotalUnits;
    private PricingModel pricingModel;
    private LocalDateTime orderOpenAt;
    private LocalDateTime orderCloseAt;
    private LocalDateTime paymentDeadline;
    private LocalDate deliveryDate;
    private String deliveryTimeSlot;
    private String pickupLocation;
    private DeliveryType deliveryType;
    private BigDecimal doorstepDeliveryFee;
    private BigDecimal totalGroupSavings;
    private Boolean isRecurring;
    private String recurrencePattern;
    private List<GroupBuyItemDto> items;
    private LocalDateTime createdAt;
}
