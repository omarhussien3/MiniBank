package com.example.MiniBank.Repositories;

import com.example.MiniBank.Entities.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransferRepo extends JpaRepository<Account, Integer> {
}
