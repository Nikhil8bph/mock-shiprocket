package com.woodmistri.shiprocketmock.resources;

import com.woodmistri.shiprocketmock.dtos.request.RaiseNdrSandboxRequest;
import com.woodmistri.shiprocketmock.dtos.response.NdrListResponse;
import com.woodmistri.shiprocketmock.dtos.response.SandboxEmailLogResponse;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Sandbox Utilities", description = "Sandbox document rendering, SMTP email notification logs, and NDR simulator")
public interface SandboxHelperResource {

    @Operation(summary = "Render Sandbox Generated Document or CSV")
    @SecurityRequirements
    @GetMapping("/v1/external/sandbox/documents/{type}/{id}")
    ResponseEntity<String> renderDocument(
            @PathVariable("type") String type,
            @PathVariable("id") String id);

    @Operation(summary = "List Sent Sandbox Email Notifications")
    @GetMapping("/v1/external/sandbox/emails")
    ResponseEntity<SandboxEmailLogResponse> getEmailLogs(
            @RequestParam(required = false) Integer page,
            @RequestParam(name = "per_page", required = false) Integer perPage);

    @Operation(summary = "Raise NDR Event in Sandbox")
    @PostMapping("/v1/external/sandbox/ndr/raise")
    ResponseEntity<NdrListResponse> raiseNdr(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody RaiseNdrSandboxRequest request);
}
