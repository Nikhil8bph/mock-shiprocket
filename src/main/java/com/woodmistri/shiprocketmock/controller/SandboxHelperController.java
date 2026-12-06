package com.woodmistri.shiprocketmock.controller;

import com.woodmistri.shiprocketmock.dtos.request.RaiseNdrSandboxRequest;
import com.woodmistri.shiprocketmock.dtos.response.NdrListResponse;
import com.woodmistri.shiprocketmock.dtos.response.SandboxEmailLogResponse;
import com.woodmistri.shiprocketmock.resources.SandboxHelperResource;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import com.woodmistri.shiprocketmock.service.AccountReferenceService;
import com.woodmistri.shiprocketmock.service.DocumentService;
import com.woodmistri.shiprocketmock.service.NdrTrackingService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.Set;

@RestController
@RequiredArgsConstructor
public class SandboxHelperController implements SandboxHelperResource {

    private static final Set<String> CSV_TYPES = Set.of(
            "orders-export",
            "blocked-pincodes",
            "listings-mapped",
            "listings-unmapped",
            "listings-sample"
    );

    private final DocumentService documentService;
    private final AccountReferenceService accountReferenceService;
    private final NdrTrackingService ndrTrackingService;

    @Operation(hidden = true)
    @GetMapping("/")
    public ResponseEntity<Void> rootRedirect() {
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create("/swagger-ui.html"))
                .build();
    }

    @Override
    public ResponseEntity<String> renderDocument(
            @PathVariable("type") String type,
            @PathVariable("id") String id) {
        String content = documentService.renderSandboxDocument(type, id);
        if (type != null && CSV_TYPES.contains(type.toLowerCase())) {
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType("text/csv"))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + type.toLowerCase() + ".csv\"")
                    .body(content);
        }
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(content);
    }

    @Override
    public ResponseEntity<SandboxEmailLogResponse> getEmailLogs(
            @RequestParam(required = false) Integer page,
            @RequestParam(name = "per_page", required = false) Integer perPage) {
        return ResponseEntity.ok(accountReferenceService.getEmailLogs(page, perPage));
    }

    @Override
    public ResponseEntity<NdrListResponse> raiseNdr(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody RaiseNdrSandboxRequest request) {
        return ResponseEntity.ok(ndrTrackingService.raiseNdrSandbox(principal, request));
    }
}
