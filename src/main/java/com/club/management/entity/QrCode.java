package com.club.management.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;


import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "qr_codes")
public class QrCode {

    @Id
    @UuidGenerator
    private UUID token;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private QrCodeStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "consumed_at")
    private Instant consumedAt;

    protected QrCode() {

    }

    public QrCode(Member member) {
        this.member = member;
        this.status = QrCodeStatus.ACTIVE;
        this.createdAt = Instant.now();
    }

    public void consume() {
        if (status != QrCodeStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Only active QR codes can be consumed"
            );
        }

        this.status = QrCodeStatus.USED;
        this.consumedAt = Instant.now();
    }

    public void revoke() {
        if (status != QrCodeStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Only active QR codes can be revoked"
            );
        }

        this.status = QrCodeStatus.REVOKED;
    }

    public UUID getToken() {

        return token;
    }

    public QrCodeStatus getStatus() {

        return status;
    }

    public Member getMember() {
        return member;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getConsumedAt() {
        return consumedAt;
    }
}

