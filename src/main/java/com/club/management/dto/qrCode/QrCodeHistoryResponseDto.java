package com.club.management.dto.qrCode;

import com.club.management.entity.QrCodeStatus;

import java.time.Instant;
import java.util.UUID;

public record QrCodeHistoryResponseDto(
        UUID token,
        QrCodeStatus status,
        Instant createdAt,
        Instant consumedAt
) {
}
