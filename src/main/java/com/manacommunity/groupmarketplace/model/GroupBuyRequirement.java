package com.manacommunity.groupmarketplace.model;

import com.manacommunity.groupmarketplace.enums.RequirementStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "group_buy_requirements", schema = "manacommunity")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupBuyRequirement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "community_id", nullable = false)
    private Long communityId;

    @Column(name = "created_by_user_id", nullable = false)
    private Long createdByUserId;

    @Column(name = "created_by_name", length = 120)
    private String createdByName;

    @Column(name = "product_name", nullable = false, length = 200)
    private String productName;

    @Column(name = "category", length = 50)
    private String category;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "pack_size", length = 50) // e.g. "5 KG"
    private String packSize;

    @Column(name = "target_units")
    @Builder.Default
    private Integer targetUnits = 50;

    @Column(name = "interested_families_count")
    @Builder.Default
    private Integer interestedFamiliesCount = 1;

    @Column(name = "preferred_delivery_date")
    private LocalDate preferredDeliveryDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private RequirementStatus status = RequirementStatus.OPEN;

    @Column(name = "converted_group_buy_id")
    private Long convertedGroupBuyId;

    @OneToMany(mappedBy = "requirement", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<GroupBuyVendorOffer> offers;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
