package com.manacommunity.groupmarketplace.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupBuyDetailResponse {
    private GroupBuyResponse deal;
    private List<PriceTierDto> tiers;
    private ParticipantResponse myParticipation; // Populated if current user joined
    private Integer participantsToNextTier;
    private String nextTierLabel;
}
