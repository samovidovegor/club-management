package com.club.management.dto.qrCode;

import com.club.management.entity.QrCodeStatus;

import java.util.UUID;

public record QrCodeResponseDto(
        UUID token,
        QrCodeStatus status
) {
}
