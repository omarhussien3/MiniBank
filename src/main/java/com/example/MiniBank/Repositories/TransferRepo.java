package com.example.MiniBank.Repositories;

import com.example.MiniBank.Entities.Account;
import com.example.MiniBank.Entities.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransferRepo extends JpaRepository<Transfer, Long> {

    List<Transfer> findBySender(Account sender);

    List<Transfer> findByRecipient(Account recipient);
}
