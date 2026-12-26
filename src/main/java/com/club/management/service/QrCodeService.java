package com.club.management.service;

import com.club.management.dto.entry.EntryResponseDto;
import com.club.management.dto.qrCode.QrCodeHistoryResponseDto;
import com.club.management.entity.Member;
import com.club.management.entity.MemberStatus;
import com.club.management.entity.QrCode;
import com.club.management.entity.QrCodeStatus;
import com.club.management.exception.EntryDeniedException;
import com.club.management.exception.MemberNotFoundException;
import com.club.management.exception.QrCodeConflictException;
import com.club.management.repository.MemberRepository;
import com.club.management.repository.QrCodeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class QrCodeService {

    private final QrCodeRepository qrCodeRepository;
    private final MemberRepository memberRepository;
    private final MemberService memberService;

    public QrCodeService(
            QrCodeRepository qrCodeRepository, MemberRepository memberRepository,
            MemberService memberService
    ) {
        this.qrCodeRepository = qrCodeRepository;
        this.memberRepository = memberRepository;
        this.memberService = memberService;
    }

    @Transactional
    public QrCode issueQrCode(Long memberId) {

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));

        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new QrCodeConflictException(
                    "Cannot issue QR code for inactive member"
            );
        }

        boolean activeQrExists = qrCodeRepository
                .findByMemberIdAndStatus(
                        memberId,
                        QrCodeStatus.ACTIVE
                )
                .isPresent();
        if (activeQrExists) {
            throw new QrCodeConflictException(
                    "Member already has an active QR code"
            );
        }
        QrCode qrCode = new QrCode(member);

        return qrCodeRepository.save(qrCode);
    }

    @Transactional
    public QrCode consumeQrCode(UUID token) {

        QrCode qrCode = qrCodeRepository
                .findByTokenAndStatus(token, QrCodeStatus.ACTIVE)
                .orElseThrow(() -> new EntryDeniedException(
                        "QR code is invalid or already used"
                ));

        Member member = qrCode.getMember();

        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new EntryDeniedException(
                    "Member is not active"
            );
        }

        qrCode.consume();

        qrCodeRepository.flush();

        QrCode newQrCode = new QrCode(member);
        return qrCodeRepository.save(newQrCode);
    }

    @Transactional
    public void revokeActiveQrCode(Long memberId) {
        memberService.getMemberById(memberId);

        QrCode qrCode = qrCodeRepository
                .findByMemberIdAndStatus(memberId, QrCodeStatus.ACTIVE)
                .orElseThrow(() -> new QrCodeConflictException(
                        "Member does not have an active QR code"
                ));

        qrCode.revoke();

    }

    @Transactional(readOnly = true)
    public List<QrCodeHistoryResponseDto> getQrCodeHistory(Long memberId) {
        memberService.getMemberById(memberId);

        return qrCodeRepository
                .findAllByMemberIdOrderByCreatedAtDesc(memberId)
                .stream()
                .map(qrCode -> new QrCodeHistoryResponseDto(
                        qrCode.getToken(),
                        qrCode.getStatus(),
                        qrCode.getCreatedAt(),
                        qrCode.getConsumedAt()
                ))
                .toList();
    }

    @Transactional
    public EntryResponseDto enterClub(UUID token) {
            QrCode newQrCode = consumeQrCode(token);
            Member member = newQrCode.getMember();

            return new EntryResponseDto(
                    member.getId(),
                    member.getFirstName(),
                    member.getLastName(),
                    member.getMiddleName(),
                    newQrCode.getToken()
            );
    }

}


