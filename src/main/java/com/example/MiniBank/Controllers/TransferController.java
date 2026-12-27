package com.example.MiniBank.Controllers;


import com.example.MiniBank.DTO.TransferHistoryResponse;
import com.example.MiniBank.DTO.TransferRequest;
import com.example.MiniBank.DTO.TransferResponse;
import com.example.MiniBank.Service.TransferService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class TransferController {

    private final TransferService transferService;

    @PostMapping("/transfers")
    public ResponseEntity<TransferResponse> transfer(
            @RequestBody TransferRequest request) {

        return ResponseEntity.ok(
                transferService.transfer(request)
        );
    }

    @GetMapping("/me/transfers")
    public ResponseEntity<List<TransferHistoryResponse>> getMyTransfers() {

        return ResponseEntity.ok(
                transferService.getMyTransfers()
        );
    }
}