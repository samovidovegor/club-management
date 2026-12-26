package com.club.management.dto.entry;

import java.util.UUID;

public record EntryResponseDto(
        Long memberId,
        String firstName,
        String lastName,
        String middleName,
        UUID newQrToken
) {
}