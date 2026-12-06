package com.woodmistri.shiprocketmock.resources;

import com.woodmistri.shiprocketmock.dtos.request.*;
import com.woodmistri.shiprocketmock.dtos.response.*;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(name = "Labels | Manifests | Invoice", description = "Generate and print manifests, labels, invoices, and combined documents")
public interface DocumentResource {

    @Operation(summary = "Generate Manifest")
    @PostMapping("/v1/external/manifests/generate")
    ResponseEntity<GenerateManifestResponse> generateManifest(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody GenerateManifestRequest request);

    @Operation(summary = "Print Manifest")
    @PostMapping("/v1/external/manifests/print")
    ResponseEntity<PrintManifestResponse> printManifest(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody PrintManifestRequest request);

    @Operation(summary = "Generate Label")
    @PostMapping("/v1/external/courier/generate/label")
    ResponseEntity<GenerateLabelResponse> generateLabel(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody GenerateLabelRequest request);

    @Operation(summary = "Generate Invoice")
    @PostMapping("/v1/external/orders/print/invoice")
    ResponseEntity<GenerateInvoiceResponse> generateInvoice(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody GenerateInvoiceRequest request);

    @Operation(summary = "Generate Label + Invoice (Combined)")
    @PostMapping("/v1/external/courier/generate/label-invoice")
    ResponseEntity<GenerateCombinedLabelInvoiceResponse> generateCombinedLabelInvoice(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody GenerateCombinedLabelInvoiceRequest request);
}
