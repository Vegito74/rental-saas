package com.winterhold.rental_saas.controller.system;


import com.winterhold.rental_saas.dto.request.auth.LoginRequest;
import com.winterhold.rental_saas.dto.request.auth.RefreshTokenRequest;
import com.winterhold.rental_saas.dto.response.auth.LoginResponse;
import com.winterhold.rental_saas.service.SystemAuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/system/auth")
@RequiredArgsConstructor
public class SystemAuthController {

    private final SystemAuthService systemAuthService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest){
        LoginResponse response = systemAuthService.login(
                request,
                httpRequest.getRemoteAddr(),
                httpRequest.getHeader("User-Agent")
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @Valid @RequestBody RefreshTokenRequest request){
        systemAuthService.logout(request.refreshToken());
        return ResponseEntity.noContent().build();
    }

}
