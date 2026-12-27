package com.example.MiniBank.Service;

import com.example.MiniBank.DTO.TransferHistoryResponse;
import com.example.MiniBank.DTO.TransferRequest;
import com.example.MiniBank.DTO.TransferResponse;
import com.example.MiniBank.Entities.Account;
import com.example.MiniBank.Entities.Transfer;
import com.example.MiniBank.Repositories.AccountRepo;
import com.example.MiniBank.Repositories.TransferRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final TransferRepo transferRepo;
    private final AccountRepo accountRepo;

    @Transactional
    public TransferResponse transfer(TransferRequest request) {

        String username = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        Account sender = accountRepo.findByUserName(username)
                .orElseThrow(() ->
                        new RuntimeException("Sender account not found"));

        Account recipient = accountRepo
                .findByAccountNumber(request.getRecipientAccountNumber())
                .orElseThrow(() ->
                        new RuntimeException("Recipient account not found"));

        BigDecimal amount = request.getAmount();

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException(
                    "Amount must be greater than zero");
        }

        if (sender.getId().equals(recipient.getId())) {
            throw new RuntimeException(
                    "Sender account and recipient account cannot be the same");
        }

        if (sender.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException(
                    "Insufficient balance");
        }

        sender.setBalance(
                sender.getBalance().subtract(amount)
        );

        recipient.setBalance(
                recipient.getBalance().add(amount)
        );

        accountRepo.save(sender);
        accountRepo.save(recipient);

        Transfer transfer = new Transfer();

        transfer.setSender(sender);
        transfer.setRecipient(recipient);
        transfer.setAmount(amount);
        transfer.setDate(LocalDateTime.now());

        Transfer savedTransfer = transferRepo.save(transfer);

        return new TransferResponse(
                savedTransfer.getId(),
                savedTransfer.getDate()
        );
    }

    public List<TransferHistoryResponse> getMyTransfers() {

        String username = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        Account currentAccount = accountRepo.findByUserName(username)
                .orElseThrow(() ->
                        new RuntimeException("Account not found"));

        List<Transfer> sentTransfers =
                transferRepo.findBySender(currentAccount);

        List<Transfer> receivedTransfers =
                transferRepo.findByRecipient(currentAccount);

        List<TransferHistoryResponse> history =
                new ArrayList<>();

        for (Transfer transfer : sentTransfers) {

            TransferHistoryResponse response =
                    new TransferHistoryResponse();

            response.setDirection("SENT");

            response.setAmount(
                    transfer.getAmount()
            );

            response.setCounterpartyAccountNumber(
                    transfer.getRecipient().getAccountNumber()
            );

            response.setTime(
                    transfer.getDate()
            );

            history.add(response);
        }

        for (Transfer transfer : receivedTransfers) {

            TransferHistoryResponse response =
                    new TransferHistoryResponse();

            response.setDirection("RECEIVED");

            response.setAmount(
                    transfer.getAmount()
            );

            response.setCounterpartyAccountNumber(
                    transfer.getSender().getAccountNumber()
            );

            response.setTime(
                    transfer.getDate()
            );

            history.add(response);
        }

        history.sort(
                Comparator.comparing(
                        TransferHistoryResponse::getTime
                ).reversed()
        );

        return history;
    }
}