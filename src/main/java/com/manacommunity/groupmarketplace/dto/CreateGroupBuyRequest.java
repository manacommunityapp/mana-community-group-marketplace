package com.manacommunity.groupmarketplace.dto;

import com.manacommunity.groupmarketplace.enums.DeliveryType;
import com.manacommunity.groupmarketplace.enums.GroupType;
import com.manacommunity.groupmarketplace.enums.PricingModel;
import com.manacommunity.groupmarketplace.enums.TargetFallbackRule;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CreateGroupBuyRequest {

    private Long vendorId;
    private String vendorName;

    @NotBlank
    private String title;

    private String description;
    private String category;

    @NotNull
    private GroupType groupType;

    private Integer minimumParticipants;
    private Integer targetParticipants;

    private PricingModel pricingModel;
    private TargetFallbackRule targetFallbackRule;

    private LocalDateTime orderOpenAt;
    private LocalDateTime orderCloseAt;
    private LocalDateTime paymentDeadline;

    private LocalDate deliveryDate;
    private String deliveryTimeSlot;
    private String pickupLocation;

    private DeliveryType deliveryType;
    private BigDecimal doorstepDeliveryFee;

    private Boolean isRecurring;
    private String recurrencePattern;

    @NotEmpty
    @Valid
    private List<GroupBuyItemDto> items;

    private List<PriceTierDto> tiers; // Global tiers if not set per-item
}
