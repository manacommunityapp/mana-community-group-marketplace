package com.manacommunity.groupmarketplace.dto;

import com.manacommunity.groupmarketplace.enums.OfferStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VendorOfferResponse {
    private Long id;
    private Long requirementId;
    private Long vendorId;
    private String vendorName;
    private BigDecimal offeredUnitPrice;
    private Integer minOrderQuantity;
    private LocalDate deliveryDate;
    private OfferStatus status;
    private String notes;
    private LocalDateTime createdAt;
}
