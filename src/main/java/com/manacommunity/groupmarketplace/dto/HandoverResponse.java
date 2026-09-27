package com.manacommunity.groupmarketplace.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HandoverResponse {
    private Boolean verified;
    private String message;
    private String handoverPackageCode;
    private String residentName;
    private String flatNumber;
    private String tower;
    private Integer totalPackages;
    private LocalDateTime collectedAt;
}
