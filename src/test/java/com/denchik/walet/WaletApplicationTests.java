package com.denchik.walet;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class WalletIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private WalletRepository walletRepository;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void testConcurrentDeposit() throws Exception {
        UUID walletId = UUID.randomUUID();
        walletRepository.save(new WalletEntity(walletId, 0L));

        int threadCount = 100;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);

        WalletDto requestDto = WalletDto.builder()
                .walletId(walletId)
                .operationType(WalletDto.OperationType.DEPOSIT)
                .amount(10L)
                .build();

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    mockMvc.perform(post("/api/v1/wallet")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestDto)));
                } catch (Exception ignored) {
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();

        WalletEntity wallet = walletRepository.findById(walletId).orElseThrow();
        assertEquals(1000L, wallet.getAmount(), "Баланс должен быть ровно 1000 при конкурентной нагрузке");
    }

    @Test
    void testInsufficientFunds() throws Exception {
        UUID walletId = UUID.randomUUID();
        walletRepository.save(new WalletEntity(walletId, 50L));

        WalletDto requestDto = WalletDto.builder()
                .walletId(walletId)
                .operationType(WalletDto.OperationType.WITHDRAW)
                .amount(100L)
                .build();

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }
}
