package com.denchik.walet;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WalletService {
    private final WalletRepository walletRepository;

    @Transactional
    public WalletDto processOperation(WalletDto walletDto) {
        WalletEntity wallet = walletRepository.findByIdForUpdate(walletDto.getWalletId())
                .orElseThrow(() -> new WalletNotFoundException("Кошель не найден"));

        switch (walletDto.getOperationType()) {
            case DEPOSIT -> {
                wallet.setAmount(wallet.getAmount() +  walletDto.getAmount());
            }
            case WITHDRAW -> {
                if (wallet.getAmount() < walletDto.getAmount()) {
                    throw new NotEnouhgFundsException("Недостаточно средств");
                }
                wallet.setAmount(wallet.getAmount() - walletDto.getAmount());
            }
        }

        walletRepository.save(wallet);

        return WalletMapper.toDto(wallet);
    }

    @Transactional(readOnly = true)
    public WalletDto getWallet(UUID id) {
        return walletRepository.findById(id)
                .map(WalletMapper::toDto)
                .orElseThrow(() -> new WalletNotFoundException("Кошель не найден"));
    }


}
