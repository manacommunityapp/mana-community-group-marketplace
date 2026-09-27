package com.manacommunity.groupmarketplace.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
public class JoinGroupBuyRequest {

    private String flatNumber;
    private String tower;
    private String contactPhone;

    @NotEmpty
    @Valid
    private List<ItemSelection> items;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ItemSelection {
        @NotNull
        private Long groupBuyItemId;

        @NotNull
        private Integer quantity;
    }
}
