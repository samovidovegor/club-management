
package com.club.management.service;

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
    void shouldReturnMemberWhenMemberExists() {
        Member member = new Member("Иван", "Иванов", "Иванович");

        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));

        Member result = memberService.getMemberById(1L);

        assertSame(member, result);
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
        Member blockedMember = new Member("Петр", "Петрович", null);

        when(memberRepository.findByStatusNot(MemberStatus.DELETED))
                .thenReturn(List.of(activeMember, blockedMember));

        List<Member> result = memberService.getAllMembers();

        assertEquals(2, result.size());
        assertTrue(result.contains(activeMember));
        assertTrue(result.contains(blockedMember));

        verify(memberRepository)
                .findByStatusNot(MemberStatus.DELETED);
    }

    @Test
    void shouldCreateMember() {
        Member savedMember = new Member("Иван", "Иванов", "Иванович");

        when(memberRepository.save(any(Member.class)))
                .thenReturn(savedMember);

        Member result = memberService.createMember(
                "Иван",
                "Иванов",
                "Иванович"
        );

        assertSame(savedMember, result);

        verify(memberRepository).save(any(Member.class));
    }

    @Test
    void shouldUpdateMemberName() {
        Member member = new Member("Иван", "Иванов", "Иванович");

        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));

        Member result = memberService.updateMember(
                1L,
                "Петр",
                "Петров",
                null
        );

        assertSame(member, result);
        assertEquals("Петр", result.getFirstName());
        assertEquals("Петров", result.getLastName());
        assertNull(result.getMiddleName());
    }

    @Test
    void shouldBlockMember() {
        Member member = new Member("Иван", "Иванов", null);

        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));

        Member result = memberService.blockMember(1L);

        assertEquals(MemberStatus.BLOCKED, result.getStatus());
    }

    @Test
    void shouldUnblockMember() {
        Member member = new Member("Иван", "Иванов", null);
        member.block();

        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));

        Member result = memberService.unblockMember(1L);

        assertEquals(MemberStatus.ACTIVE, result.getStatus());
    }

    @Test
    void shouldSoftDeleteMember() {
        Member member = new Member("Иван", "Иванов", null);

        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));

        Member result = memberService.deleteMember(1L);

        assertEquals(MemberStatus.DELETED, result.getStatus());
    }
}
