package com.manacommunity.groupmarketplace.dto;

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
public class VendorDashboardResponse {
    private Long activeDealsCount;
    private Long upcomingDealsCount;
    private Long completedDealsCount;
    private BigDecimal totalRevenue;
    private List<GroupBuyResponse> activeOrders;
}
