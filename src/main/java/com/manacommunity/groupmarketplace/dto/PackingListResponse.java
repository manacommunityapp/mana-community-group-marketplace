package com.manacommunity.groupmarketplace.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackingListResponse {
    private String groupBuyRef;
    private String title;
    private String communityName;
    private Long vendorId;
    private String vendorName;
    private LocalDate deliveryDate;
    private String deliveryTimeSlot;
    private String pickupLocation;
    private Integer totalParticipants;
    private BigDecimal totalOrderValue;

    // Consolidated Product Summary: e.g. "Rice 5KG": 20 packs (100 KG)
    private Map<String, Integer> consolidatedProductTotals;

    // Flat-by-Flat Individual Packing List
    private List<FlatPackageDto> flatPackages;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FlatPackageDto {
        private String handoverPackageCode; // e.g. "GB1024-A204"
        private String flatNumber;
        private String tower;
        private String residentName;
        private String contactPhone;
        private List<PackageItemDto> items;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PackageItemDto {
        private String productName;
        private String packSize;
        private Integer quantity;
    }
}
