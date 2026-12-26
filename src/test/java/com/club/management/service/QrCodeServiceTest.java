package com.club.management.service;

import com.club.management.dto.member.MemberResponseDto;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QrCodeServiceTest {

    @Mock
    private QrCodeRepository qrCodeRepository;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private MemberService memberService;

    @InjectMocks
    private QrCodeService qrCodeService;

    private Member activeMember;

    @BeforeEach
    void setUp() {
        activeMember = new Member("Иван", "Иванов", "Иванович");
    }

    private MemberResponseDto activeMemberDto() {
        return new MemberResponseDto(
                10L,
                "Иван",
                "Иванов",
                "Иванович",
                MemberStatus.ACTIVE,
                Instant.now()
        );
    }

    private QrCode persistQrCode(QrCode qrCode) {
        ReflectionTestUtils.setField(qrCode, "token", UUID.randomUUID());
        return qrCode;
    }

    @Test
    void issueQrCodeCreatesAndSavesActiveTokenForActiveMember() {
        when(memberRepository.findById(10L))
                .thenReturn(Optional.of(activeMember));

        when(qrCodeRepository.findByMemberIdAndStatus(10L, QrCodeStatus.ACTIVE))
                .thenReturn(Optional.empty());

        when(qrCodeRepository.save(any(QrCode.class)))
                .thenAnswer(invocation ->
                        persistQrCode(invocation.getArgument(0)));

        QrCode result = qrCodeService.issueQrCode(10L);

        assertNotNull(result.getToken());
        assertEquals(QrCodeStatus.ACTIVE, result.getStatus());
        assertSame(activeMember, result.getMember());

        verify(qrCodeRepository).save(result);
    }

    @Test
    void issueQrCodeRejectsBlockedMember() {
        activeMember.block();

        when(memberRepository.findById(10L))
                .thenReturn(Optional.of(activeMember));

        assertThrows(
                QrCodeConflictException.class,
                () -> qrCodeService.issueQrCode(10L)
        );

        verify(qrCodeRepository, never()).save(any());
    }

    @Test
    void issueQrCodeRejectsWhenMemberAlreadyHasActiveToken() {
        when(memberRepository.findById(10L))
                .thenReturn(Optional.of(activeMember));

        when(qrCodeRepository.findByMemberIdAndStatus(10L, QrCodeStatus.ACTIVE))
                .thenReturn(Optional.of(new QrCode(activeMember)));

        assertThrows(
                QrCodeConflictException.class,
                () -> qrCodeService.issueQrCode(10L)
        );

        verify(qrCodeRepository, never()).save(any());
    }

    @Test
    void issueQrCodePropagatesMemberNotFound() {
        when(memberRepository.findById(404L))
                .thenReturn(Optional.empty());

        assertThrows(
                MemberNotFoundException.class,
                () -> qrCodeService.issueQrCode(404L)
        );

        verifyNoInteractions(qrCodeRepository);
    }

    @Test
    void consumeQrCodeMarksOldTokenUsedAndCreatesReplacement() {
        QrCode oldQr = persistQrCode(new QrCode(activeMember));
        UUID token = oldQr.getToken();

        when(qrCodeRepository.findByTokenAndStatus(token, QrCodeStatus.ACTIVE))
                .thenReturn(Optional.of(oldQr));

        when(qrCodeRepository.save(any(QrCode.class)))
                .thenAnswer(invocation ->
                        persistQrCode(invocation.getArgument(0)));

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

        assertThrows(
                EntryDeniedException.class,
                () -> qrCodeService.consumeQrCode(token)
        );

        verify(qrCodeRepository, never()).save(any());
    }

    @Test
    void consumeQrCodeRejectsWhenMemberIsBlocked() {
        activeMember.block();

        QrCode qr = persistQrCode(new QrCode(activeMember));
        UUID token = qr.getToken();

        when(qrCodeRepository.findByTokenAndStatus(token, QrCodeStatus.ACTIVE))
                .thenReturn(Optional.of(qr));

        assertThrows(
                EntryDeniedException.class,
                () -> qrCodeService.consumeQrCode(token)
        );

        assertEquals(QrCodeStatus.ACTIVE, qr.getStatus());
        verify(qrCodeRepository, never()).save(any());
    }

    @Test
    void revokeActiveQrCodeChangesStatusToRevoked() {
        QrCode qr = persistQrCode(new QrCode(activeMember));

        when(memberService.getMemberById(10L))
                .thenReturn(activeMemberDto());

        when(qrCodeRepository.findByMemberIdAndStatus(10L, QrCodeStatus.ACTIVE))
                .thenReturn(Optional.of(qr));

        qrCodeService.revokeActiveQrCode(10L);

        assertEquals(QrCodeStatus.REVOKED, qr.getStatus());
        verify(qrCodeRepository, never()).save(any());
    }

    @Test
    void revokeActiveQrCodeRejectsWhenNoActiveTokenExists() {
        when(memberService.getMemberById(10L))
                .thenReturn(activeMemberDto());

        when(qrCodeRepository.findByMemberIdAndStatus(10L, QrCodeStatus.ACTIVE))
                .thenReturn(Optional.empty());

        assertThrows(
                QrCodeConflictException.class,
                () -> qrCodeService.revokeActiveQrCode(10L)
        );
    }

    @Test
    void historyReturnsRepositoryRecordsMappedToDtos() {
        QrCode newest = persistQrCode(new QrCode(activeMember));
        QrCode older = persistQrCode(new QrCode(activeMember));
        older.consume();

        when(memberService.getMemberById(10L))
                .thenReturn(activeMemberDto());

        when(qrCodeRepository.findAllByMemberIdOrderByCreatedAtDesc(10L))
                .thenReturn(List.of(newest, older));

        List<QrCodeHistoryResponseDto> result =
                qrCodeService.getQrCodeHistory(10L);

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

        assertThrows(
                MemberNotFoundException.class,
                () -> qrCodeService.getQrCodeHistory(404L)
        );

        verify(qrCodeRepository, never())
                .findAllByMemberIdOrderByCreatedAtDesc(anyLong());
    }

    @Test
    void enterClubReturnsEntryResponseDto() {
        QrCode oldQr = persistQrCode(new QrCode(activeMember));
        UUID token = oldQr.getToken();

        when(qrCodeRepository.findByTokenAndStatus(token, QrCodeStatus.ACTIVE))
                .thenReturn(Optional.of(oldQr));

        when(qrCodeRepository.save(any(QrCode.class)))
                .thenAnswer(invocation ->
                        persistQrCode(invocation.getArgument(0)));

        EntryResponseDto result = qrCodeService.enterClub(token);

        assertEquals("Иван", result.firstName());
        assertEquals("Иванов", result.lastName());
        assertNotNull(result.newQrToken());
    }
}