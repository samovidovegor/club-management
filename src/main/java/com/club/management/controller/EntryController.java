
package com.club.management.controller;

import com.club.management.dto.entry.EntryRequestDto;
import com.club.management.dto.entry.EntryResponseDto;
import com.club.management.entity.Member;
import com.club.management.entity.QrCode;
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

        QrCode newQrCode = qrCodeService.consumeQrCode(request.token());
        Member member = newQrCode.getMember();

        return new EntryResponseDto(
                member.getId(),
                member.getFirstName(),
                member.getLastName(),
                member.getMiddleName(),
                newQrCode.getToken()
        );
    }
}
