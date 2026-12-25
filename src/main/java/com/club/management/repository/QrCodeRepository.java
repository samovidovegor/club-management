package com.club.management.repository;

import com.club.management.entity.QrCode;
import com.club.management.entity.QrCodeStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface QrCodeRepository extends JpaRepository<QrCode, UUID> {


    Optional<QrCode> findByMemberIdAndStatus(
            Long memberId,
            QrCodeStatus status
    );

    Optional<QrCode> findByTokenAndStatus(
            UUID token,
            QrCodeStatus status
    );

    List<QrCode> findAllByMemberIdOrderByCreatedAtDesc(Long memberId);

}