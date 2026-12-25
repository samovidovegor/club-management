package com.club.management.controller;

import com.club.management.dto.entry.EntryRequestDto;
import com.club.management.dto.entry.EntryResponseDto;
import com.club.management.service.QrCodeService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/entry")
public class EntryController {

    private final QrCodeService qrCodeService;

    public EntryController(QrCodeService qrCodeService) {
        this.qrCodeService = qrCodeService;
    }

    @PostMapping
    public EntryResponseDto enter(@RequestBody EntryRequestDto request) {

        return qrCodeService.enterClub(request.token());
    }
}
