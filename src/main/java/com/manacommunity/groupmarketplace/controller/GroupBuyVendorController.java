package com.manacommunity.groupmarketplace.controller;

import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.groupmarketplace.dto.GroupBuyResponse;
import com.manacommunity.groupmarketplace.dto.PackingListResponse;
import com.manacommunity.groupmarketplace.dto.VendorDashboardResponse;
import com.manacommunity.groupmarketplace.enums.GroupBuyStatus;
import com.manacommunity.groupmarketplace.service.GroupBuyPackingListService;
import com.manacommunity.groupmarketplace.service.GroupBuyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/group-buy/vendor")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('VENDOR', 'ADMIN', 'SUPER_ADMIN')")
public class GroupBuyVendorController {

    private final GroupBuyService groupBuyService;
    private final GroupBuyPackingListService packingListService;

    /**
     * GET /api/group-buy/vendor/dashboard
     * Vendor dashboard metrics and active orders.
     */
    @GetMapping("/dashboard")
    public ResponseEntity<VendorDashboardResponse> getVendorDashboard(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<GroupBuyResponse> orders = groupBuyService.getVendorOrders(principal.getId());

        long active = orders.stream().filter(o -> o.getStatus() != GroupBuyStatus.COMPLETED && o.getStatus() != GroupBuyStatus.CANCELLED).count();
        long completed = orders.stream().filter(o -> o.getStatus() == GroupBuyStatus.COMPLETED).count();

        BigDecimal revenue = orders.stream()
                .filter(o -> o.getStatus() == GroupBuyStatus.COMPLETED || o.getStatus() == GroupBuyStatus.DELIVERED)
                .map(o -> o.getItems() != null ? o.getItems().stream()
                        .map(i -> i.getCurrentGroupPrice().multiply(BigDecimal.valueOf(i.getTotalUnitsOrdered() != null ? i.getTotalUnitsOrdered() : 0)))
                        .reduce(BigDecimal.ZERO, BigDecimal::add) : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return ResponseEntity.ok(VendorDashboardResponse.builder()
                .activeDealsCount(active)
                .upcomingDealsCount(0L)
                .completedDealsCount(completed)
                .totalRevenue(revenue)
                .activeOrders(orders)
                .build());
    }

    /**
     * GET /api/group-buy/vendor/{id}/packing-list
     * Download or view consolidated vendor packing list and flat-wise package codes (e.g. GB1024-A204).
     */
    @GetMapping("/{id}/packing-list")
    public ResponseEntity<PackingListResponse> getPackingList(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(packingListService.generatePackingList(communityId, id));
    }

    /**
     * PUT /api/group-buy/vendor/{id}/status
     * Vendor updates order fulfillment status (e.g. VENDOR_PREPARING, READY_FOR_DELIVERY, DELIVERED).
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<GroupBuyResponse> updateOrderStatus(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @RequestParam GroupBuyStatus status) {
        Long communityId = principal.getAppUser().getCommunity().getId();
        return ResponseEntity.ok(groupBuyService.updateStatus(communityId, id, status));
    }
}
