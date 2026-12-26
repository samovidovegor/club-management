package com.club.management.dto.member;

import com.club.management.entity.MemberStatus;

import java.time.Instant;

public record MemberResponseDto(
        Long id,
        String firstName,
        String lastName,
        String middleName,
        MemberStatus status,
        Instant createdAt
) {
}
