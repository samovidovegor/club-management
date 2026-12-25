package com.club.management.service;

import com.club.management.entity.Member;
import com.club.management.entity.MemberStatus;
import com.club.management.exception.MemberNotFoundException;
import com.club.management.repository.MemberRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @Transactional
    public Member createMember(
            String firstName,
            String lastName,
            String middleName
    ) {
        Member member = new Member(
                firstName,
                lastName,
                middleName
        );
        return memberRepository.save(member);
    }

    @Transactional(readOnly = true)
    public Member getMemberById(Long id) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() ->
                        new MemberNotFoundException(id)
                );

        if (member.getStatus() == MemberStatus.DELETED) {
            throw new MemberNotFoundException(id);
        }

        return member;
    }

    @Transactional(readOnly = true)
    public List<Member> getAllMembers() {
        return memberRepository.findByStatusNot(MemberStatus.DELETED);
    }


    @Transactional
    public Member updateMember(
            Long id,
            String firstName,
            String lastName,
            String middleName
    ) {
        Member member = getMemberById(id);

        member.updateName(
                firstName,
                lastName,
                middleName
        );

        return member;
    }

    @Transactional
    public Member blockMember(Long id) {
        Member member = getMemberById(id);

        member.block();

        return member;
    }

    @Transactional
    public Member unblockMember(Long id) {
        Member member = getMemberById(id);
        member.unblock();
        return member;
    }

    @Transactional
    public Member deleteMember(Long id) {
        Member member = getMemberById(id);
        member.delete();
        return member;
    }


}
