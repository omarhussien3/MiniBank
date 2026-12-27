package com.example.MiniBank.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class TransferResponse {
    private Long transferId;
    private LocalDateTime timestamp;
}
