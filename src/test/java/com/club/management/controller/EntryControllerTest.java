package com.club.management.controller;

import com.club.management.dto.entry.*;
import com.club.management.entity.*;
import com.club.management.exception.*;
import com.club.management.entity.Member;
import com.club.management.entity.QrCode;
import com.club.management.exception.EntryDeniedException;
import com.club.management.exception.GlobalExceptionHandler;
import com.club.management.service.QrCodeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class EntryControllerTest {
    private QrCodeService service;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        service = mock(QrCodeService.class);
        mvc = MockMvcBuilders.standaloneSetup(new EntryController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void validTokenReturnsMemberAndReplacementToken() throws Exception {
        UUID oldToken = UUID.randomUUID();
        UUID newToken = UUID.randomUUID();

        EntryResponseDto response = new EntryResponseDto(
                1L,
                "Иван",
                "Иванов",
                "Иванович",
                newToken
        );

        when(service.enterClub(oldToken)).thenReturn(response);

        mvc.perform(post("/api/v1/entry")
                        .contentType("application/json")
                        .content("{\"token\":\"" + oldToken + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Иван"))
                .andExpect(jsonPath("$.newQrToken").value(newToken.toString()));
    }

    @Test
    void invalidTokenReturns403() throws Exception {
        UUID token = UUID.randomUUID();
        when(service.enterClub(token))
                .thenThrow(new EntryDeniedException("QR code is invalid or already used"));

        mvc.perform(post("/api/v1/entry")
                        .contentType("application/json")
                        .content("{\"token\":\"" + token + "\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }
}
