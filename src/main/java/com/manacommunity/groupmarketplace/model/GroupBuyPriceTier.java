package com.manacommunity.groupmarketplace.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "group_buy_price_tiers", schema = "manacommunity")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupBuyPriceTier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_buy_id", nullable = false)
    private GroupBuy groupBuy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_buy_item_id")
    private GroupBuyItem groupBuyItem;

    @Column(name = "community_id", nullable = false)
    private Long communityId;

    @Column(name = "min_participants")
    private Integer minParticipants;

    @Column(name = "max_participants")
    private Integer maxParticipants;

    @Column(name = "min_quantity")
    private Integer minQuantity;

    @Column(name = "max_quantity")
    private Integer maxQuantity;

    @Column(name = "tier_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal tierPrice;

    @Column(name = "discount_percentage", precision = 5, scale = 2)
    private BigDecimal discountPercentage;

    @Column(name = "tier_label", length = 100) // e.g. "20+ Families: ₹280"
    private String tierLabel;

    @Column(name = "is_unlocked")
    @Builder.Default
    private Boolean isUnlocked = false;
}
