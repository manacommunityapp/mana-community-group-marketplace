package com.manacommunity.groupmarketplace.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class VendorOfferRequest {

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal offeredUnitPrice;

    private Integer minOrderQuantity;
    private LocalDate deliveryDate;
    private String notes;
}
