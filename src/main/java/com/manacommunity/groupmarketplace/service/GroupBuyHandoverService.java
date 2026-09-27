package com.manacommunity.groupmarketplace.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.manacommunity.groupmarketplace.dto.HandoverResponse;
import com.manacommunity.groupmarketplace.dto.HandoverVerifyRequest;
import com.manacommunity.groupmarketplace.enums.ParticipantStatus;
import com.manacommunity.groupmarketplace.model.GroupBuyParticipant;
import com.manacommunity.groupmarketplace.repository.GroupBuyParticipantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

@Slf4j
@Service
@RequiredArgsConstructor
public class GroupBuyHandoverService {

    private final GroupBuyParticipantRepository participantRepository;
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * Generate 6-digit OTP and QR code for a participant after order locking/payment.
     */
    public void generatePickupCredentials(GroupBuyParticipant participant) {
        String otp = String.format("%06d", RANDOM.nextInt(1_000_000));
        participant.setPickupOtp(otp);

        String packageCode = String.format("GB%d-%s",
                participant.getGroupBuyId(),
                participant.getFlatNumber() != null ? participant.getFlatNumber().replace(" ", "") : "RES");
        participant.setHandoverPackageCode(packageCode);

        // Generate Base64 QR code containing verification payload
        try {
            String qrPayload = String.format("MANA_GB:%d:%s:%s",
                    participant.getGroupBuyId(), packageCode, otp);
            String qrBase64 = generateQrBase64(qrPayload);
            participant.setPickupQrCodeBase64(qrBase64);
        } catch (Exception e) {
            log.warn("QR code generation failed for participant {}: {}", participant.getId(), e.getMessage());
        }
    }

    /**
     * Verify pickup OTP or QR payload and mark the participant order as COLLECTED.
     */
    @Transactional
    public HandoverResponse verifyAndHandover(Long communityId, Long securityUserId, HandoverVerifyRequest request) {
        GroupBuyParticipant participant = null;

        if (request.getPickupOtp() != null && !request.getPickupOtp().isBlank()) {
            participant = participantRepository.findByPickupOtp(request.getPickupOtp().trim()).orElse(null);
        } else if (request.getHandoverPackageCode() != null && !request.getHandoverPackageCode().isBlank()) {
            participant = participantRepository.findByHandoverPackageCode(request.getHandoverPackageCode().trim()).orElse(null);
        }

        if (participant == null) {
            return HandoverResponse.builder()
                    .verified(false)
                    .message("Invalid Pickup OTP or Package Code. No matching order found.")
                    .build();
        }

        if (!participant.getCommunityId().equals(communityId)) {
            return HandoverResponse.builder()
                    .verified(false)
                    .message("Order belongs to a different community.")
                    .build();
        }

        if (participant.getStatus() == ParticipantStatus.COLLECTED) {
            return HandoverResponse.builder()
                    .verified(true)
                    .message("Order was already collected on " + participant.getCollectedAt())
                    .handoverPackageCode(participant.getHandoverPackageCode())
                    .residentName(participant.getUserName())
                    .flatNumber(participant.getFlatNumber())
                    .tower(participant.getTower())
                    .collectedAt(participant.getCollectedAt())
                    .build();
        }

        participant.setStatus(ParticipantStatus.COLLECTED);
        participant.setCollectedAt(LocalDateTime.now());
        participant.setCollectedByUserId(securityUserId);
        participantRepository.save(participant);

        log.info("Handover verified for package {} by security/staff {}",
                participant.getHandoverPackageCode(), securityUserId);

        return HandoverResponse.builder()
                .verified(true)
                .message("Order verified successfully. Hand over package to resident.")
                .handoverPackageCode(participant.getHandoverPackageCode())
                .residentName(participant.getUserName())
                .flatNumber(participant.getFlatNumber())
                .tower(participant.getTower())
                .totalPackages(participant.getItems() != null ? participant.getItems().size() : 1)
                .collectedAt(participant.getCollectedAt())
                .build();
    }

    private String generateQrBase64(String content) throws Exception {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(content, BarcodeFormat.QR_CODE, 300, 300);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);
        return Base64.getEncoder().encodeToString(outputStream.toByteArray());
    }
}
