
package com.club.management.controller;

import com.club.management.dto.member.MemberCreateRequestDto;
import com.club.management.dto.member.MemberUpdateRequestDto;
import com.club.management.dto.member.MemberResponseDto;
import com.club.management.entity.MemberStatus;
import com.club.management.exception.GlobalExceptionHandler;
import com.club.management.exception.MemberNotFoundException;
import com.club.management.service.MemberService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MemberControllerTest {

    private MemberService memberService;
    private MockMvc mvc;

    private MemberResponseDto memberResponseDto;

    @BeforeEach
    void setUp() {
        memberService = mock(MemberService.class);

        mvc = MockMvcBuilders.standaloneSetup(new MemberController(memberService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        memberResponseDto = new MemberResponseDto(
                1L,
                "Иван",
                "Иванов",
                "Иванович",
                MemberStatus.ACTIVE,
                Instant.now()
        );
    }

    @Test
    void getMemberReturnsDto() throws Exception {
        when(memberService.getMemberById(1L)).thenReturn(memberResponseDto);

        mvc.perform(get("/api/v1/members/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Иван"))
                .andExpect(jsonPath("$.lastName").value("Иванов"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void getMissingMemberReturns404() throws Exception {
        when(memberService.getMemberById(404L))
                .thenThrow(new MemberNotFoundException(404L));

        mvc.perform(get("/api/v1/members/404"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/api/v1/members/404"));
    }

    @Test
    void getAllMembersReturnsList() throws Exception {
        MemberResponseDto secondMember = new MemberResponseDto(
                2L,
                "Петр",
                "Петров",
                "Петрович",
                MemberStatus.ACTIVE,
                Instant.now()
        );

        when(memberService.getAllMembers())
                .thenReturn(List.of(memberResponseDto, secondMember));

        mvc.perform(get("/api/v1/members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].firstName").value("Иван"));
    }

    @Test
    void createMemberReturns201AndResponseBody() throws Exception {
        when(memberService.createMember(any(MemberCreateRequestDto.class)))
                .thenReturn(memberResponseDto);

        mvc.perform(post("/api/v1/members")
                        .contentType("application/json")
                        .content("""
                                {
                                    "firstName": "Иван",
                                    "lastName": "Иванов",
                                    "middleName": "Иванович"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("Иван"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        verify(memberService).createMember(any(MemberCreateRequestDto.class));
    }

    @Test
    void createMemberRejectsBlankFirstName() throws Exception {
        mvc.perform(post("/api/v1/members")
                        .contentType("application/json")
                        .content("""
                                {
                                    "firstName": " ",
                                    "lastName": "Иванов",
                                    "middleName": null
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(memberService, never())
                .createMember(any(MemberCreateRequestDto.class));
    }

    @Test
    void updateMemberReturnsUpdatedDto() throws Exception {
        MemberResponseDto updatedMember = new MemberResponseDto(
                1L,
                "Петр",
                "Петров",
                null,
                MemberStatus.ACTIVE,
                Instant.now()
        );

        when(memberService.updateMember(eq(1L), any(MemberUpdateRequestDto.class)))
                .thenReturn(updatedMember);

        mvc.perform(put("/api/v1/members/1")
                        .contentType("application/json")
                        .content("""
                                {
                                    "firstName": "Петр",
                                    "lastName": "Петров",
                                    "middleName": null
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Петр"))
                .andExpect(jsonPath("$.lastName").value("Петров"));

        verify(memberService)
                .updateMember(eq(1L), any(MemberUpdateRequestDto.class));
    }

    @Test
    void deleteMemberReturns204() throws Exception {
        mvc.perform(delete("/api/v1/members/1"))
                .andExpect(status().isNoContent());

        verify(memberService).deleteMember(1L);
    }

    @Test
    void blockAndUnblockReturn204() throws Exception {
        mvc.perform(patch("/api/v1/members/1/block"))
                .andExpect(status().isNoContent());

        mvc.perform(patch("/api/v1/members/1/unblock"))
                .andExpect(status().isNoContent());

        verify(memberService).blockMember(1L);
        verify(memberService).unblockMember(1L);
    }
}
