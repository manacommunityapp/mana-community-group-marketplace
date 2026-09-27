package com.manacommunity.groupmarketplace.dto;

import com.manacommunity.groupmarketplace.enums.ParticipantStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParticipantResponse {
    private Long id;
    private Long groupBuyId;
    private Long communityId;
    private Long userId;
    private String userName;
    private String flatNumber;
    private String tower;
    private ParticipantStatus status;
    private BigDecimal totalOriginalAmount;
    private BigDecimal discountAmount;
    private BigDecimal finalAmountToPay;
    private String pickupOtp;
    private String pickupQrCodeBase64;
    private String handoverPackageCode;
    private LocalDateTime joinedAt;
    private LocalDateTime paidAt;
    private LocalDateTime collectedAt;
    private List<ParticipantItemDto> items;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ParticipantItemDto {
        private Long groupBuyItemId;
        private String productName;
        private String packSize;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal totalPrice;
    }
}
