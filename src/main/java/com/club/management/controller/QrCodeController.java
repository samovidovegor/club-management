package com.club.management.controller;

import com.club.management.dto.qrCode.QrCodeHistoryResponseDto;
import com.club.management.dto.qrCode.QrCodeResponseDto;
import com.club.management.entity.QrCode;
import com.club.management.service.QrCodeService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/members")
public class QrCodeController {

    private final QrCodeService qrCodeService;

    public QrCodeController(QrCodeService qrCodeService) {
        this.qrCodeService = qrCodeService;
    }

    @PostMapping("/{memberId}/qr-codes")
    @ResponseStatus(HttpStatus.CREATED)
    public QrCodeResponseDto issueQrCode(@PathVariable Long memberId) {

        QrCode qrCode = qrCodeService.issueQrCode(memberId);

        return new QrCodeResponseDto(
                qrCode.getToken(),
                qrCode.getStatus()
        );
    }

    @GetMapping("/{memberId}/qr-codes")
    public List<QrCodeHistoryResponseDto> getQrCodeHistory(
            @PathVariable Long memberId
    ) {
        return qrCodeService.getQrCodeHistory(memberId);
    }

    @DeleteMapping("/{memberId}/qr-codes/active")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revokeActiveQrCode(@PathVariable Long memberId) {
        qrCodeService.revokeActiveQrCode(memberId);
    }

}
