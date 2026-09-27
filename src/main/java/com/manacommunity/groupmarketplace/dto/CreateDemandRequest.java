package com.manacommunity.groupmarketplace.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateDemandRequest {

    @NotBlank
    private String productName;

    private String category;
    private String description;
    private String packSize;
    private Integer targetUnits;
    private LocalDate preferredDeliveryDate;
}
