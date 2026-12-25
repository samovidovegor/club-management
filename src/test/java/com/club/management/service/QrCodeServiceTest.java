package com.club.management.service;

import com.club.management.dto.qrCode.QrCodeHistoryResponseDto;
import com.club.management.entity.*;
import com.club.management.entity.Member;
import com.club.management.entity.QrCode;
import com.club.management.entity.QrCodeStatus;
import com.club.management.exception.EntryDeniedException;
import com.club.management.exception.MemberNotFoundException;
import com.club.management.exception.QrCodeConflictException;
import com.club.management.repository.QrCodeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QrCodeServiceTest {

    @Mock QrCodeRepository qrCodeRepository;
    @Mock
    MemberService memberService;
    @InjectMocks
    QrCodeService qrCodeService;

    private Member activeMember;

    @BeforeEach
    void setUp() {
        activeMember = new Member("Иван", "Иванов", "Иванович");
    }

    @Test
    void issueQrCodeCreatesAndSavesActiveTokenForActiveMember() {
        when(memberService.getMemberById(10L)).thenReturn(activeMember);
        when(qrCodeRepository.findByMemberIdAndStatus(10L, QrCodeStatus.ACTIVE))
                .thenReturn(Optional.empty());
        when(qrCodeRepository.save(any(QrCode.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        QrCode result = qrCodeService.issueQrCode(10L);

        assertNotNull(result.getToken());
        assertEquals(QrCodeStatus.ACTIVE, result.getStatus());
        assertSame(activeMember, result.getMember());
        verify(qrCodeRepository).save(result);
    }

    @Test
    void issueQrCodeRejectsBlockedMember() {
        activeMember.block();
        when(memberService.getMemberById(10L)).thenReturn(activeMember);

        assertThrows(QrCodeConflictException.class,
                () -> qrCodeService.issueQrCode(10L));
        verify(qrCodeRepository, never()).save(any());
    }

    @Test
    void issueQrCodeRejectsWhenMemberAlreadyHasActiveToken() {
        when(memberService.getMemberById(10L)).thenReturn(activeMember);
        when(qrCodeRepository.findByMemberIdAndStatus(10L, QrCodeStatus.ACTIVE))
                .thenReturn(Optional.of(new QrCode(activeMember)));

        assertThrows(QrCodeConflictException.class,
                () -> qrCodeService.issueQrCode(10L));
        verify(qrCodeRepository, never()).save(any());
    }

    @Test
    void issueQrCodePropagatesMemberNotFound() {
        when(memberService.getMemberById(404L))
                .thenThrow(new MemberNotFoundException(404L));

        assertThrows(MemberNotFoundException.class,
                () -> qrCodeService.issueQrCode(404L));
        verifyNoInteractions(qrCodeRepository);
    }

    @Test
    void consumeQrCodeMarksOldTokenUsedAndCreatesReplacement() {
        UUID token = UUID.randomUUID();
        QrCode oldQr = new QrCode(activeMember);
        when(qrCodeRepository.findByTokenAndStatus(token, QrCodeStatus.ACTIVE))
                .thenReturn(Optional.of(oldQr));
        when(qrCodeRepository.save(any(QrCode.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        QrCode replacement = qrCodeService.consumeQrCode(token);

        assertEquals(QrCodeStatus.USED, oldQr.getStatus());
        assertNotNull(oldQr.getConsumedAt());
        assertEquals(QrCodeStatus.ACTIVE, replacement.getStatus());
        assertNotEquals(oldQr.getToken(), replacement.getToken());
        assertSame(activeMember, replacement.getMember());
        verify(qrCodeRepository).flush();
        verify(qrCodeRepository).save(replacement);
    }

    @Test
    void consumeQrCodeRejectsUnknownOrInactiveToken() {
        UUID token = UUID.randomUUID();
        when(qrCodeRepository.findByTokenAndStatus(token, QrCodeStatus.ACTIVE))
                .thenReturn(Optional.empty());

        assertThrows(EntryDeniedException.class,
                () -> qrCodeService.consumeQrCode(token));
        verify(qrCodeRepository, never()).save(any());
    }

    @Test
    void consumeQrCodeRejectsWhenMemberIsBlocked() {
        activeMember.block();
        QrCode qr = new QrCode(activeMember);
        UUID token = qr.getToken();
        when(qrCodeRepository.findByTokenAndStatus(token, QrCodeStatus.ACTIVE))
                .thenReturn(Optional.of(qr));

        assertThrows(EntryDeniedException.class,
                () -> qrCodeService.consumeQrCode(token));
        assertEquals(QrCodeStatus.ACTIVE, qr.getStatus());
        verify(qrCodeRepository, never()).save(any());
    }

    @Test
    void revokeActiveQrCodeChangesStatusToRevoked() {
        QrCode qr = new QrCode(activeMember);
        when(memberService.getMemberById(10L)).thenReturn(activeMember);
        when(qrCodeRepository.findByMemberIdAndStatus(10L, QrCodeStatus.ACTIVE))
                .thenReturn(Optional.of(qr));

        qrCodeService.revokeActiveQrCode(10L);

        assertEquals(QrCodeStatus.REVOKED, qr.getStatus());
        verify(qrCodeRepository, never()).save(any());
    }

    @Test
    void revokeActiveQrCodeRejectsWhenNoActiveTokenExists() {
        when(memberService.getMemberById(10L)).thenReturn(activeMember);
        when(qrCodeRepository.findByMemberIdAndStatus(10L, QrCodeStatus.ACTIVE))
                .thenReturn(Optional.empty());

        assertThrows(QrCodeConflictException.class,
                () -> qrCodeService.revokeActiveQrCode(10L));
    }

    @Test
    void historyReturnsRepositoryRecordsMappedToDtos() {
        QrCode newest = new QrCode(activeMember);
        QrCode older = new QrCode(activeMember);
        older.consume();
        when(memberService.getMemberById(10L)).thenReturn(activeMember);
        when(qrCodeRepository.findAllByMemberIdOrderByCreatedAtDesc(10L))
                .thenReturn(List.of(newest, older));

        List<QrCodeHistoryResponseDto> result = qrCodeService.getQrCodeHistory(10L);

        assertEquals(2, result.size());
        assertEquals(newest.getToken(), result.get(0).token());
        assertEquals(QrCodeStatus.ACTIVE, result.get(0).status());
        assertEquals(older.getToken(), result.get(1).token());
        assertEquals(QrCodeStatus.USED, result.get(1).status());
        assertNotNull(result.get(1).consumedAt());
    }

    @Test
    void historyRejectsUnknownMember() {
        when(memberService.getMemberById(404L))
                .thenThrow(new MemberNotFoundException(404L));

        assertThrows(MemberNotFoundException.class,
                () -> qrCodeService.getQrCodeHistory(404L));
        verify(qrCodeRepository, never())
                .findAllByMemberIdOrderByCreatedAtDesc(anyLong());
    }
}
