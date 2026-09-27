package com.manacommunity.groupmarketplace.model;

import com.manacommunity.groupmarketplace.enums.ParticipantStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "group_buy_participants", schema = "manacommunity",
       uniqueConstraints = {@UniqueConstraint(columnNames = {"group_buy_id", "user_id"})})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupBuyParticipant {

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

    @Column(name = "flat_number", length = 50)
    private String flatNumber;

    @Column(name = "tower", length = 50)
    private String tower;

    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private ParticipantStatus status = ParticipantStatus.JOINED;

    @Column(name = "total_original_amount", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal totalOriginalAmount = BigDecimal.ZERO;

    @Column(name = "discount_amount", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "final_amount_to_pay", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal finalAmountToPay = BigDecimal.ZERO;

    @Column(name = "pickup_otp", length = 6)
    private String pickupOtp; // 6-digit verification code

    @Column(name = "pickup_qr_code_base64", columnDefinition = "TEXT")
    private String pickupQrCodeBase64;

    @Column(name = "handover_package_code", length = 64) // e.g. "GB1024-A204"
    private String handoverPackageCode;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @Column(name = "payment_transaction_id")
    private Long paymentTransactionId;

    @Column(name = "collected_at")
    private LocalDateTime collectedAt;

    @Column(name = "collected_by_user_id")
    private Long collectedByUserId;

    @OneToMany(mappedBy = "participant", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<GroupBuyParticipantItem> items;

    @CreationTimestamp
    @Column(name = "joined_at", updatable = false)
    private LocalDateTime joinedAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
