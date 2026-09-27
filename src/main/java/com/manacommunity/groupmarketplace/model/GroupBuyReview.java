package com.manacommunity.groupmarketplace.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "group_buy_reviews", schema = "manacommunity")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupBuyReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "group_buy_id", nullable = false)
    private Long groupBuyId;

    @Column(name = "community_id", nullable = false)
    private Long communityId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "user_name", length = 120)
    private String userName;

    @Column(name = "vendor_id")
    private Long vendorId;

    @Column(name = "overall_rating", nullable = false)
    private Integer overallRating; // 1 to 5

    @Column(name = "product_quality_rating")
    private Integer productQualityRating; // 1 to 5

    @Column(name = "price_rating")
    private Integer priceRating; // 1 to 5

    @Column(name = "delivery_rating")
    private Integer deliveryRating; // 1 to 5

    @Column(name = "packaging_rating")
    private Integer packagingRating; // 1 to 5

    @Column(name = "comment", length = 2000)
    private String comment;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
