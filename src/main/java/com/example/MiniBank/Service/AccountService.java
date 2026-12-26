package com.example.MiniBank.Service;

import com.example.MiniBank.Entities.Account;
import com.example.MiniBank.Repositories.AccountRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepo accountRepo;

    public Account createAccount(Account account) {
        return accountRepo.save(account);
    }

    public List<Account> findAll() {
        return accountRepo.findAll();
    }

    public Account findById(Long id) {
        return accountRepo.findById(id).get();
    }

    public Account updateAccount(Long id, Account account) {

        Account existingAccount = findById(id);

        existingAccount.setUserName(account.getUserName());
        existingAccount.setPassword(account.getPassword());
        existingAccount.setBalance(account.getBalance());
        existingAccount.setAccountNumber(account.getAccountNumber());

        return accountRepo.save(existingAccount);
    }
}


