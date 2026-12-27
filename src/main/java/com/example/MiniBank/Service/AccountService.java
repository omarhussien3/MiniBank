package com.example.MiniBank.Service;

import com.example.MiniBank.DTO.AuthResponse;
import com.example.MiniBank.DTO.LoginRequest;
import com.example.MiniBank.DTO.SignupRequest;
import com.example.MiniBank.Entities.Account;
import com.example.MiniBank.Repositories.AccountRepo;
import com.example.MiniBank.Security.CustomUserDetailsService;
import com.example.MiniBank.Security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepo accountRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    public Account createAccount(Account account) {
        account.setPassword(passwordEncoder.encode(account.getPassword()));
        if (account.getBalance() == null) {
            account.setBalance(BigDecimal.ZERO);
        }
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
        if (account.getPassword() != null && !account.getPassword().isBlank()) {
            existingAccount.setPassword(passwordEncoder.encode(account.getPassword()));
        }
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

    public AuthResponse signup(SignupRequest request) {
        if (accountRepo.existsByUserName(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        if (accountRepo.existsByAccountNumber(request.getAccountNumber())) {
            throw new RuntimeException("Account number already exists");
        }

        Account account = new Account();
        account.setAccountNumber(request.getAccountNumber());
        account.setUserName(request.getUsername());
        account.setPassword(passwordEncoder.encode(request.getPassword()));
        account.setBalance(BigDecimal.ZERO);

        Account saved = accountRepo.save(account);
        UserDetails userDetails = userDetailsService.loadUserByUsername(saved.getUserName());
        String token = jwtService.generateToken(userDetails);

        return new AuthResponse(
                token,
                saved.getId(),
                saved.getAccountNumber(),
                saved.getUserName()
        );
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        Account account = accountRepo.findByUserName(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Username not found"));

        UserDetails userDetails = userDetailsService.loadUserByUsername(account.getUserName());
        String token = jwtService.generateToken(userDetails);

        return new AuthResponse(
                token,
                account.getId(),
                account.getAccountNumber(),
                account.getUserName()
        );
    }

    public Account deposit(Long id, BigDecimal amount) {
        Account account = findById(id);

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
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