package com.example.MiniBank.Service;

import com.example.MiniBank.Config.SecurityConfig;
import com.example.MiniBank.Controllers.AuthController;
import com.example.MiniBank.DTO.LoginRequest;
import com.example.MiniBank.DTO.SignupRequest;
import com.example.MiniBank.Entities.Account;
import com.example.MiniBank.Repositories.AccountRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepo accountRepo;
    private final SecurityConfig securityConfig;


    public Account createAccount(Account account) {
        return accountRepo.save(account);
    }

    public List<Account> findAll() {
        return accountRepo.findAll();
    }

    public Account findById(Long id) {
        return accountRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));
    }

    public Account updateAccount(Long id, Account account) {

        Account existingAccount = findById(id);

        existingAccount.setUserName(account.getUserName());
        existingAccount.setPassword(account.getPassword());
        existingAccount.setBalance(account.getBalance());
        existingAccount.setAccountNumber(account.getAccountNumber());

        return accountRepo.save(existingAccount);
    }
    public void deleteAccount(Long id) {
        if (!accountRepo.existsById(id)) {
            throw new RuntimeException("Account not found");
        }

        accountRepo.deleteById(id);
    }




    public Account signup(SignupRequest request) {

        if (accountRepo.existsByUserName(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        if (accountRepo.existsByAccountNumber(request.getAccountNumber())) {
            throw new RuntimeException("Account number already exists");
        }

        Account account = new Account();

        account.setAccountNumber(request.getAccountNumber());
        account.setUserName(request.getUsername());
        account.setPassword(
                securityConfig.passwordEncoder().encode(request.getPassword())
        );
        account.setBalance(BigDecimal.ZERO);

        return accountRepo.save(account);
    }

    public Account login(LoginRequest request) {

        Account account = accountRepo.findByUserName(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Username not found"));

        if (!securityConfig.passwordEncoder().matches(
                request.getPassword(),
                account.getPassword()
        )) {
            throw new RuntimeException("Wrong password");
        }

        return account;
    }

    public Account deposit(Long id, BigDecimal amount) {

        Account account = findById(id);

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Amount must be greater than zero");
        }

        account.setBalance(account.getBalance().add(amount));

        return accountRepo.save(account);
    }
    public Account getMyAccount(String userName) {

        return accountRepo.findByUserName(userName)
                .orElseThrow(() -> new RuntimeException("Account not found"));
    }



}


