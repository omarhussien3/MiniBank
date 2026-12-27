package com.example.MiniBank.DTO;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class TransferHistoryResponse {
    private String direction;
    private BigDecimal amount;
    private Long counterpartyAccountNumber;
    private LocalDateTime time;
}
