package com.woodmistri.shiprocketmock.resources;

import com.woodmistri.shiprocketmock.dtos.request.LoginRequest;
import com.woodmistri.shiprocketmock.dtos.response.LoginResponse;
import com.woodmistri.shiprocketmock.dtos.response.MessageResponse;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(name = "Authentication API", description = "Shiprocket token generation and logout endpoints")
public interface AuthResource {

    @Operation(summary = "Generate Auth Token", description = "Authenticates an API user and returns a Bearer token valid for 240 hours")
    @SecurityRequirements
    @PostMapping("/v1/external/auth/login")
    ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request);

    @Operation(summary = "Token Logout", description = "Revokes the current Bearer token")
    @PostMapping("/v1/external/auth/logout")
    ResponseEntity<MessageResponse> logout(@AuthenticationPrincipal AuthUserPrincipal principal);
}
