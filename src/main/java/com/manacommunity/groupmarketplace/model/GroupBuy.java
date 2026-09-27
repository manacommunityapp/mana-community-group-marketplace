package com.manacommunity.groupmarketplace.model;

import com.manacommunity.groupmarketplace.enums.*;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "group_buys", schema = "manacommunity")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupBuy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "group_buy_ref", nullable = false, unique = true, length = 64)
    private String groupBuyRef; // e.g. GB-20260925-001024

    @Column(name = "community_id", nullable = false)
    private Long communityId;

    @Column(name = "created_by_user_id", nullable = false)
    private Long createdByUserId;

    @Column(name = "vendor_id")
    private Long vendorId;

    @Column(name = "vendor_name", length = 150)
    private String vendorName;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", length = 2000)
    private String description;

    @Column(name = "category", length = 50)
    private String category; // Grocery, Dairy, Fruits & Vegetables, Water, Cleaning

    @Enumerated(EnumType.STRING)
    @Column(name = "group_type", nullable = false, length = 30)
    @Builder.Default
    private GroupType groupType = GroupType.VENDOR_OFFER;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private GroupBuyStatus status = GroupBuyStatus.OPEN;

    @Column(name = "minimum_participants")
    @Builder.Default
    private Integer minimumParticipants = 5;

    @Column(name = "target_participants")
    @Builder.Default
    private Integer targetParticipants = 20;

    @Column(name = "current_participants")
    @Builder.Default
    private Integer currentParticipants = 0;

    @Column(name = "current_total_units")
    @Builder.Default
    private Integer currentTotalUnits = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "pricing_model", length = 30)
    @Builder.Default
    private PricingModel pricingModel = PricingModel.TIERED_BY_FAMILIES;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_fallback_rule", length = 30)
    @Builder.Default
    private TargetFallbackRule targetFallbackRule = TargetFallbackRule.CONTINUE_AT_LOWER_TIER;

    @Column(name = "order_open_at")
    private LocalDateTime orderOpenAt;

    @Column(name = "order_close_at")
    private LocalDateTime orderCloseAt;

    @Column(name = "payment_deadline")
    private LocalDateTime paymentDeadline;

    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    @Column(name = "delivery_time_slot", length = 100)
    private String deliveryTimeSlot; // e.g. "Saturday 8:00 AM - 10:00 AM"

    @Column(name = "pickup_location", length = 200)
    private String pickupLocation; // e.g. "Community Clubhouse"

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_type", length = 30)
    @Builder.Default
    private DeliveryType deliveryType = DeliveryType.COMMUNITY_PICKUP;

    @Column(name = "doorstep_delivery_fee", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal doorstepDeliveryFee = BigDecimal.ZERO;

    @Column(name = "total_group_savings", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal totalGroupSavings = BigDecimal.ZERO;

    @Column(name = "is_recurring")
    @Builder.Default
    private Boolean isRecurring = false;

    @Column(name = "recurrence_pattern", length = 50)
    private String recurrencePattern; // WEEKLY_FRIDAY, MONTHLY_FIRST_SATURDAY

    @OneToMany(mappedBy = "groupBuy", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<GroupBuyItem> items;

    @OneToMany(mappedBy = "groupBuy", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<GroupBuyPriceTier> priceTiers;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
