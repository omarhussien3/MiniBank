package com.example.MiniBank.Controllers;


import com.example.MiniBank.DTO.PaginationResponse;
import com.example.MiniBank.DTO.TransferHistoryResponse;
import com.example.MiniBank.DTO.TransferRequest;
import com.example.MiniBank.DTO.TransferResponse;
import com.example.MiniBank.Service.TransferService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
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
    }@GetMapping("/me/transfers")
    public ResponseEntity<PaginationResponse<TransferHistoryResponse>> getMyTransfers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "3") int size,
            HttpServletRequest request
    ) {

        Page<TransferHistoryResponse> transfers =
                transferService.getMyTransfers(page, size);

        String baseUrl = request.getRequestURL().toString();

        String nextUrl = transfers.hasNext()
                ? String.format("%s?page=%d&size=%d", baseUrl, page + 1, size)
                : null;

        String previousUrl = transfers.hasPrevious()
                ? String.format("%s?page=%d&size=%d", baseUrl, page - 1, size)
                : null;

        PaginationResponse<TransferHistoryResponse> paginatedResponse =
                new PaginationResponse<>(
                        transfers.getContent(),
                        transfers.getNumber(),
                        transfers.getTotalPages(),
                        transfers.getTotalElements(),
                        transfers.hasNext(),
                        transfers.hasPrevious(),
                        nextUrl,
                        previousUrl
                );

        return ResponseEntity.ok(paginatedResponse);
    }
}