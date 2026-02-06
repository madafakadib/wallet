package com.denchik.walet;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;
import lombok.Data;
import java.util.UUID;

@Data
@Builder
public class WalletDto {

    @NotNull
    private UUID walletId;

    @NotNull
    private OperationType operationType;

    @NotNull
    @Positive
    private Long amount;

    public enum OperationType {
        DEPOSIT,
        WITHDRAW
    }
}
