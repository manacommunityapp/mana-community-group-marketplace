package com.manacommunity.groupmarketplace.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupBuyItemDto {
    private Long id;

    @NotBlank
    private String productName;

    private String unit;
    private String packSize;

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal individualPrice;

    private BigDecimal currentGroupPrice;
    private String skuCode;
    private String imageUrl;
    private String description;
    private Integer maxQtyPerFamily;
    private Integer totalUnitsOrdered;

    private List<PriceTierDto> tiers;
}
