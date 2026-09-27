package com.manacommunity.groupmarketplace.dto;

import lombok.Data;

@Data
public class HandoverVerifyRequest {
    private String pickupOtp;
    private String handoverPackageCode;
}
