package com.club.management.controller;

import com.club.management.dto.member.MemberCreateRequestDto;
import com.club.management.dto.member.MemberResponseDto;
import com.club.management.dto.member.MemberUpdateRequestDto;
import com.club.management.entity.Member;
import com.club.management.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping("/{id}")
    public MemberResponseDto getMemberById(@PathVariable Long id) {

        Member member = memberService.getMemberById(id);

        return new MemberResponseDto(
                member.getId(),
                member.getFirstName(),
                member.getLastName(),
                member.getMiddleName(),
                member.getStatus(),
                member.getCreatedAt()
        );
    }

    @GetMapping
    public List<MemberResponseDto> getAllMembers() {

        List<Member> members = memberService.getAllMembers();

        return members.stream()
                .map(member -> new MemberResponseDto(
                        member.getId(),
                        member.getFirstName(),
                        member.getLastName(),
                        member.getMiddleName(),
                        member.getStatus(),
                        member.getCreatedAt()
                ))
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponseDto createMember(
            @Valid @RequestBody MemberCreateRequestDto request
    ) {
        Member member = memberService.createMember(
                request.firstName(),
                request.lastName(),
                request.middleName()
        );

        return new MemberResponseDto(
                member.getId(),
                member.getFirstName(),
                member.getLastName(),
                member.getMiddleName(),
                member.getStatus(),
                member.getCreatedAt()
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMember(@PathVariable Long id) {
        memberService.deleteMember(id);
    }

    @PatchMapping("/{id}/block")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void blockMember(@PathVariable Long id) {
        memberService.blockMember(id);
    }

    @PatchMapping("/{id}/unblock")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unblockMember(@PathVariable Long id) {
        memberService.unblockMember(id);
    }

    @PutMapping("/{id}")
    public MemberResponseDto updateMember(
            @PathVariable Long id,
            @Valid @RequestBody MemberUpdateRequestDto request
    ) {
        Member member = memberService.updateMember(
                id,
                request.firstName(),
                request.lastName(),
                request.middleName()
        );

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
