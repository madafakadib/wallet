package com.denchik.walet;

public class WalletMapper {
    public static WalletDto toDto(WalletEntity walletEntity) {
        return WalletDto.builder()
                .walletId(walletEntity.getWalletUUID())
                .amount(walletEntity.getAmount())
                .build();
    }

    public static WalletEntity toEntity(WalletDto walletDto) {
        return WalletEntity.builder()
                .walletUUID(walletDto.getWalletId())
                .amount(walletDto.getAmount())
                .build();
    }
}
