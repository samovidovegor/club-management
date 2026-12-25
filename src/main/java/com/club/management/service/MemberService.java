
package com.club.management.service;

import com.club.management.dto.member.MemberCreateRequestDto;
import com.club.management.dto.member.MemberResponseDto;
import com.club.management.dto.member.MemberUpdateRequestDto;
import com.club.management.entity.Member;
import com.club.management.entity.MemberStatus;
import com.club.management.exception.MemberNotFoundException;
import com.club.management.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @Transactional
    public MemberResponseDto createMember(MemberCreateRequestDto request) {
        Member member = new Member(
                request.firstName(),
               request.lastName(),
                request.middleName()
        );

        return toDto(memberRepository.save(member));
    }

    @Transactional(readOnly = true)
    public MemberResponseDto getMemberById(Long id) {
        Member member = findActiveMemberById(id);
        return toDto(member);
    }

    @Transactional(readOnly = true)
    public List<MemberResponseDto> getAllMembers() {
        return memberRepository.findByStatusNot(MemberStatus.DELETED)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public MemberResponseDto updateMember(
            Long id,
            MemberUpdateRequestDto request
    ) {
        Member member = findActiveMemberById(id);

        member.updateName(
                request.firstName(),
                request.lastName(),
                request.middleName()
        );

        return toDto(member);
    }

    @Transactional
    public MemberResponseDto blockMember(Long id) {
        Member member = findActiveMemberById(id);
        member.block();
        return toDto(member);
    }

    @Transactional
    public MemberResponseDto unblockMember(Long id) {
        Member member = findActiveMemberById(id);
        member.unblock();
        return toDto(member);
    }

    @Transactional
    public MemberResponseDto deleteMember(Long id) {
        Member member = findActiveMemberById(id);
        member.delete();
        return toDto(member);
    }

    private Member findActiveMemberById(Long id) {
        return memberRepository.findById(id)
                .filter(member -> member.getStatus() != MemberStatus.DELETED)
                .orElseThrow(() -> new MemberNotFoundException(id));
    }

    private MemberResponseDto toDto(Member member) {
        return new MemberResponseDto(
                member.getId(),
                member.getFirstName(),
                member.getLastName(),
                member.getMiddleName(),
                member.getStatus(),
                member.getCreatedAt()
        );
    }
}
