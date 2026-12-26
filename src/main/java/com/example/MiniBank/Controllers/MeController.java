package com.example.MiniBank.Controllers;

import com.example.MiniBank.Entities.Account;
import com.example.MiniBank.Service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class MeController {

    private final AccountService accountService;

    @GetMapping("/account")
    public Account getMyAccount(Authentication authentication) {

        String userName = authentication.getName();

        return accountService.getMyAccount(userName);
    }

}