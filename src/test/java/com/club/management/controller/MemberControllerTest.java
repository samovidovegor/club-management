package com.club.management.controller;

import com.club.management.dto.member.*;
import com.club.management.entity.*;
import com.club.management.entity.Member;
import com.club.management.exception.GlobalExceptionHandler;
import com.club.management.exception.MemberNotFoundException;
import com.club.management.service.MemberService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MemberControllerTest {
    private MemberService service;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        service = mock(MemberService.class);
        mvc = MockMvcBuilders.standaloneSetup(new MemberController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getMemberReturnsDto() throws Exception {
        Member member = new Member("Иван", "Иванов", null);
        when(service.getMemberById(1L)).thenReturn(member);

        mvc.perform(get("/api/v1/members/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Иван"))
                .andExpect(jsonPath("$.lastName").value("Иванов"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void getMissingMemberReturns404() throws Exception {
        when(service.getMemberById(404L)).thenThrow(new MemberNotFoundException(404L));

        mvc.perform(get("/api/v1/members/404"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/api/v1/members/404"));
    }

    @Test
    void getAllMembersReturnsList() throws Exception {
        when(service.getAllMembers()).thenReturn(List.of(
                new Member("Иван", "Иванов", null),
                new Member("Петр", "Петров", "Петрович")));

        mvc.perform(get("/api/v1/members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].firstName").value("Иван"));
    }

    @Test
    void createMemberReturns201AndResponseBody() throws Exception {
        Member member = new Member("Иван", "Иванов", "Иванович");
        when(service.createMember("Иван", "Иванов", "Иванович")).thenReturn(member);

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
    }

    @Test
    void createMemberRejectsBlankFirstName() throws Exception {
        mvc.perform(post("/api/v1/members")
                        .contentType("application/json")
                        .content("""
                                {"firstName":" ","lastName":"Иванов","middleName":null}
                                """))
                .andExpect(status().isBadRequest());
        verify(service, never()).createMember(anyString(), anyString(), any());
    }

    @Test
    void updateMemberReturnsUpdatedDto() throws Exception {
        Member member = new Member("Петр", "Петров", null);
        when(service.updateMember(1L, "Петр", "Петров", null)).thenReturn(member);

        mvc.perform(put("/api/v1/members/1")
                        .contentType("application/json")
                        .content("""
                                {"firstName":"Петр","lastName":"Петров","middleName":null}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Петр"));
    }

    @Test
    void deleteMemberReturns204() throws Exception {
        mvc.perform(delete("/api/v1/members/1"))
                .andExpect(status().isNoContent());
        verify(service).deleteMember(1L);
    }

    @Test
    void blockAndUnblockReturn204() throws Exception {
        mvc.perform(patch("/api/v1/members/1/block"))
                .andExpect(status().isNoContent());
        mvc.perform(patch("/api/v1/members/1/unblock"))
                .andExpect(status().isNoContent());
        verify(service).blockMember(1L);
        verify(service).unblockMember(1L);
    }
}
