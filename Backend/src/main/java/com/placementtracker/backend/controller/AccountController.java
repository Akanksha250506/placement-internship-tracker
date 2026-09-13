package com.placementtracker.backend.controller;

import com.placementtracker.backend.dto.AccountProfileResponse;
import com.placementtracker.backend.dto.AccountProfileUpdateRequest;
import com.placementtracker.backend.dto.ChangePasswordRequest;
import com.placementtracker.backend.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/account")
public class AccountController {
    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/profile")
    public AccountProfileResponse getProfile(Authentication authentication) {
        return accountService.getProfile(authentication.getName());
    }

    @PutMapping("/profile")
    public AccountProfileResponse updateProfile(Authentication authentication,
            @Valid @RequestBody AccountProfileUpdateRequest request) {
        return accountService.updateProfile(authentication.getName(), request);
    }

    @PutMapping("/change-password")
    public ResponseEntity<Void> changePassword(Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request) {
        accountService.changePassword(authentication.getName(), request);
        return ResponseEntity.noContent().build();
    }
}
