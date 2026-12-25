
package com.club.management.controller;

import com.club.management.dto.member.MemberCreateRequestDto;
import com.club.management.dto.member.MemberResponseDto;
import com.club.management.dto.member.MemberUpdateRequestDto;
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
        return memberService.getMemberById(id);
    }

    @GetMapping
    public List<MemberResponseDto> getAllMembers() {
        return memberService.getAllMembers();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponseDto createMember(
            @Valid @RequestBody MemberCreateRequestDto request
    ) {
        return memberService.createMember(request);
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
        return memberService.updateMember(id, request);
    }
}
