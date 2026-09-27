package com.manacommunity.groupmarketplace.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "group_buy_participant_items", schema = "manacommunity")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupBuyParticipantItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "participant_id", nullable = false)
    private GroupBuyParticipant participant;

    @Column(name = "group_buy_item_id", nullable = false)
    private Long groupBuyItemId;

    @Column(name = "product_name", nullable = false, length = 200)
    private String productName;

    @Column(name = "pack_size", length = 50)
    private String packSize;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "original_unit_price", precision = 12, scale = 2)
    private BigDecimal originalUnitPrice;

    @Column(name = "locked_unit_price", precision = 12, scale = 2)
    private BigDecimal lockedUnitPrice;

    @Column(name = "total_price", precision = 12, scale = 2)
    private BigDecimal totalPrice;
}
