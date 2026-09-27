package com.manacommunity.groupmarketplace.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PriceTierDto {
    private Long id;
    private Long groupBuyItemId;
    private Integer minParticipants;
    private Integer maxParticipants;
    private Integer minQuantity;
    private Integer maxQuantity;

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal tierPrice;

    private BigDecimal discountPercentage;
    private String tierLabel;
    private Boolean isUnlocked;
}
