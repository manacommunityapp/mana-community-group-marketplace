package com.manacommunity.groupmarketplace.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "group_buy_items", schema = "manacommunity")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupBuyItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_buy_id", nullable = false)
    private GroupBuy groupBuy;

    @Column(name = "community_id", nullable = false)
    private Long communityId;

    @Column(name = "product_name", nullable = false, length = 200)
    private String productName;

    @Column(name = "unit", length = 30) // kg, packet, liter, can, piece
    private String unit;

    @Column(name = "pack_size", length = 50) // "5 KG", "1 L", "20 L Can"
    private String packSize;

    @Column(name = "individual_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal individualPrice;

    @Column(name = "current_group_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal currentGroupPrice;

    @Column(name = "sku_code", length = 50)
    private String skuCode;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "max_qty_per_family")
    @Builder.Default
    private Integer maxQtyPerFamily = 10;

    @Column(name = "total_units_ordered")
    @Builder.Default
    private Integer totalUnitsOrdered = 0;

    @OneToMany(mappedBy = "groupBuyItem", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<GroupBuyPriceTier> tiers;
}
