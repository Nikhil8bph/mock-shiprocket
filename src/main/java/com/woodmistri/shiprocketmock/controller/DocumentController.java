package com.woodmistri.shiprocketmock.controller;

import com.woodmistri.shiprocketmock.dtos.request.*;
import com.woodmistri.shiprocketmock.dtos.response.*;
import com.woodmistri.shiprocketmock.resources.DocumentResource;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import com.woodmistri.shiprocketmock.service.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class DocumentController implements DocumentResource {

    private final DocumentService documentService;

    @Override
    public ResponseEntity<GenerateManifestResponse> generateManifest(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody GenerateManifestRequest request) {
        return ResponseEntity.ok(documentService.generateManifest(principal, request));
    }

    @Override
    public ResponseEntity<PrintManifestResponse> printManifest(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody PrintManifestRequest request) {
        return ResponseEntity.ok(documentService.printManifest(principal, request));
    }

    @Override
    public ResponseEntity<GenerateLabelResponse> generateLabel(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody GenerateLabelRequest request) {
        return ResponseEntity.ok(documentService.generateLabel(principal, request));
    }

    @Override
    public ResponseEntity<GenerateInvoiceResponse> generateInvoice(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody GenerateInvoiceRequest request) {
        return ResponseEntity.ok(documentService.generateInvoice(principal, request));
    }

    @Override
    public ResponseEntity<GenerateCombinedLabelInvoiceResponse> generateCombinedLabelInvoice(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody GenerateCombinedLabelInvoiceRequest request) {
        return ResponseEntity.ok(documentService.generateCombinedLabelInvoice(principal, request));
    }
}
