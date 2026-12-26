package com.club.management.controller;

import com.club.management.entity.*;
import com.club.management.dto.qrCode.*;
import com.club.management.exception.*;
import com.club.management.dto.qrCode.QrCodeHistoryResponseDto;
import com.club.management.entity.Member;
import com.club.management.entity.QrCode;
import com.club.management.entity.QrCodeStatus;
import com.club.management.exception.GlobalExceptionHandler;
import com.club.management.exception.MemberNotFoundException;
import com.club.management.exception.QrCodeConflictException;
import com.club.management.service.QrCodeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class QrCodeControllerTest {
    private QrCodeService service;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        service = mock(QrCodeService.class);
        mvc = MockMvcBuilders.standaloneSetup(new QrCodeController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void issueQrReturns201AndActiveStatus() throws Exception {
        Member member = new Member("Иван", "Иванов", null);
        QrCode qr = new QrCode(member);
        ReflectionTestUtils.setField(qr, "token", UUID.randomUUID());
        when(service.issueQrCode(1L)).thenReturn(qr);

        mvc.perform(post("/api/v1/members/1/qr-codes"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value(qr.getToken().toString()))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void issueQrConflictReturns409() throws Exception {
        when(service.issueQrCode(1L))
                .thenThrow(new QrCodeConflictException("Member already has an active QR code"));

        mvc.perform(post("/api/v1/members/1/qr-codes"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void historyReturnsList() throws Exception {
        UUID token = UUID.randomUUID();
        when(service.getQrCodeHistory(1L)).thenReturn(List.of(
                new QrCodeHistoryResponseDto(token, QrCodeStatus.USED,
                        java.time.Instant.parse("2026-01-01T10:00:00Z"),
                        java.time.Instant.parse("2026-01-01T10:01:00Z"))));

        mvc.perform(get("/api/v1/members/1/qr-codes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].token").value(token.toString()))
                .andExpect(jsonPath("$[0].status").value("USED"));
    }

    @Test
    void revokeReturns204() throws Exception {
        mvc.perform(delete("/api/v1/members/1/qr-codes/active"))
                .andExpect(status().isNoContent());
        verify(service).revokeActiveQrCode(1L);
    }

    @Test
    void missingMemberInHistoryReturns404() throws Exception {
        when(service.getQrCodeHistory(404L)).thenThrow(new MemberNotFoundException(404L));

        mvc.perform(get("/api/v1/members/404/qr-codes"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
