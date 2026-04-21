package com.winterhold.rental_saas.controller.api;

import com.winterhold.rental_saas.dto.request.auth.LoginRequest;
import com.winterhold.rental_saas.dto.request.auth.RefreshTokenRequest;
import com.winterhold.rental_saas.dto.response.auth.LoginResponse;
import com.winterhold.rental_saas.dto.response.auth.TokenResponse;
import com.winterhold.rental_saas.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.antlr.v4.runtime.Token;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // POST /api/auth/login
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {

        LoginResponse response = authService.login(
                request,
                httpRequest.getRemoteAddr(),
                httpRequest.getHeader("User-Agent")
        );
        return ResponseEntity.ok(response);
    }

    // POST /api/auth/refresh
    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(
            @Valid @RequestBody RefreshTokenRequest request,
            HttpServletRequest httpRequest){
        TokenResponse response = authService.refresh(
                request.refreshToken(),
                httpRequest.getRemoteAddr()
        );
        return ResponseEntity.ok(response);
    }

    // POST /api/auth/logout
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @Valid @RequestBody RefreshTokenRequest request,
            @AuthenticationPrincipal UUID userId,
            HttpServletRequest httpRequest){
        authService.logout(
                request.refreshToken(),
                userId,
                httpRequest.getRemoteAddr()
        );
        return ResponseEntity.noContent().build();
    }

    // POST /api/auth/logout-all
    @PostMapping("/logout-all")
    public ResponseEntity<Void> logoutAll(
            @AuthenticationPrincipal UUID userId,
            HttpServletRequest httpRequest){
        authService.logoutAll(userId, httpRequest.getRemoteAddr());
        return ResponseEntity.noContent().build();
    }
}

