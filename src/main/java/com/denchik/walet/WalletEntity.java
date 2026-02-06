package com.denchik.walet;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@Table(name = "wallet")
@NoArgsConstructor
@AllArgsConstructor
public class WalletEntity {

    @Id
    @Column(name = "wallet_uuid")
    private UUID walletUUID;

    @Column(name = "amount", nullable = false)
    private Long amount;
}
