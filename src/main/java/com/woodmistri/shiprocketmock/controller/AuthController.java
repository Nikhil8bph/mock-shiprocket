package com.woodmistri.shiprocketmock.controller;

import com.woodmistri.shiprocketmock.dtos.request.LoginRequest;
import com.woodmistri.shiprocketmock.dtos.response.LoginResponse;
import com.woodmistri.shiprocketmock.dtos.response.MessageResponse;
import com.woodmistri.shiprocketmock.resources.AuthResource;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import com.woodmistri.shiprocketmock.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthController implements AuthResource {

    private final AuthService authService;

    @Override
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @Override
    public ResponseEntity<MessageResponse> logout(@AuthenticationPrincipal AuthUserPrincipal principal) {
        return ResponseEntity.ok(authService.logout(principal));
    }
}
