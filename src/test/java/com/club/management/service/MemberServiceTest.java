package com.club.management.service;

import com.club.management.dto.member.MemberCreateRequestDto;
import com.club.management.dto.member.MemberResponseDto;
import com.club.management.dto.member.MemberUpdateRequestDto;
import com.club.management.entity.Member;
import com.club.management.entity.MemberStatus;
import com.club.management.exception.MemberNotFoundException;
import com.club.management.repository.MemberRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private MemberService memberService;

    @Test
    void shouldReturnMemberDtoWhenMemberExists() {
        Member member = new Member("Иван", "Иванов", "Иванович");

        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));

        MemberResponseDto result = memberService.getMemberById(1L);

        assertEquals("Иван", result.firstName());
        assertEquals("Иванов", result.lastName());
        assertEquals("Иванович", result.middleName());
        assertEquals(MemberStatus.ACTIVE, result.status());
    }

    @Test
    void shouldThrowExceptionWhenMemberDoesNotExist() {
        when(memberRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                MemberNotFoundException.class,
                () -> memberService.getMemberById(999L)
        );
    }

    @Test
    void shouldThrowExceptionWhenMemberIsDeleted() {
        Member member = new Member("Иван", "Иванов", "Иванович");
        member.delete();

        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));

        assertThrows(
                MemberNotFoundException.class,
                () -> memberService.getMemberById(1L)
        );
    }

    @Test
    void shouldReturnAllMembersExceptDeleted() {
        Member activeMember = new Member("Иван", "Иванов", null);
        Member blockedMember = new Member("Петр", "Петров", null);

        when(memberRepository.findByStatusNot(MemberStatus.DELETED))
                .thenReturn(List.of(activeMember, blockedMember));

        List<MemberResponseDto> result = memberService.getAllMembers();

        assertEquals(2, result.size());
        assertEquals("Иван", result.get(0).firstName());
        assertEquals("Петр", result.get(1).firstName());

        verify(memberRepository)
                .findByStatusNot(MemberStatus.DELETED);
    }

    @Test
    void shouldCreateMemberDto() {
        MemberCreateRequestDto request = new MemberCreateRequestDto(
                "Иван",
                "Иванов",
                "Иванович"
        );

        Member savedMember = new Member(
                request.firstName(),
                request.lastName(),
                request.middleName()
        );

        when(memberRepository.save(any(Member.class)))
                .thenReturn(savedMember);

        MemberResponseDto result = memberService.createMember(request);

        assertEquals("Иван", result.firstName());
        assertEquals("Иванов", result.lastName());
        assertEquals("Иванович", result.middleName());
        assertEquals(MemberStatus.ACTIVE, result.status());

        verify(memberRepository).save(any(Member.class));
    }

    @Test
    void shouldUpdateMemberNameAndReturnDto() {
        Member member = new Member("Иван", "Иванов", "Иванович");

        MemberUpdateRequestDto request = new MemberUpdateRequestDto(
                "Петр",
                "Петров",
                null
        );

        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));

        MemberResponseDto result = memberService.updateMember(1L, request);

        assertEquals("Петр", result.firstName());
        assertEquals("Петров", result.lastName());
        assertNull(result.middleName());
    }

    @Test
    void shouldBlockMemberAndReturnDto() {
        Member member = new Member("Иван", "Иванов", null);

        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));

        MemberResponseDto result = memberService.blockMember(1L);

        assertEquals(MemberStatus.BLOCKED, result.status());
    }

    @Test
    void shouldUnblockMemberAndReturnDto() {
        Member member = new Member("Иван", "Иванов", null);
        member.block();

        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));

        MemberResponseDto result = memberService.unblockMember(1L);

        assertEquals(MemberStatus.ACTIVE, result.status());
    }

    @Test
    void shouldSoftDeleteMemberAndReturnDto() {
        Member member = new Member("Иван", "Иванов", null);

        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));

        MemberResponseDto result = memberService.deleteMember(1L);

        assertEquals(MemberStatus.DELETED, result.status());
    }
}