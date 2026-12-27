package com.example.MiniBank.Repositories;

import com.example.MiniBank.Entities.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountRepo extends JpaRepository<Account, Long> {
    Optional<Account> findByUserName(String userName);


    boolean existsByUserName(String userName);

    boolean existsByAccountNumber(long accountNumber);
    Optional<Account> findByAccountNumber(long accountNumber);

}

