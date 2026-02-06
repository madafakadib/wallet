package com.denchik.walet;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("api/v1")
@RequiredArgsConstructor
public class WalletController {
    private final WalletService walletService;

    @GetMapping("/wallets/{walletUuid}")
    public ResponseEntity<WalletDto> getBalance(@PathVariable UUID walletUuid) {
        return ResponseEntity.ok(walletService.getWallet(walletUuid));
    }

    @PostMapping("/wallet")
    public ResponseEntity<WalletDto> processOperation(@Valid @RequestBody WalletDto walletDto) {
        return ResponseEntity.ok(walletService.processOperation(walletDto));
    }
}
