package com.woodmistri.shiprocketmock.controller;

import com.woodmistri.shiprocketmock.dtos.response.*;
import com.woodmistri.shiprocketmock.resources.AccountReferenceResource;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import com.woodmistri.shiprocketmock.service.AccountReferenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AccountReferenceController implements AccountReferenceResource {

    private final AccountReferenceService accountReferenceService;

    @Override
    public ResponseEntity<WalletBalanceResponse> getWalletBalance(
            @AuthenticationPrincipal AuthUserPrincipal principal) {
        return ResponseEntity.ok(accountReferenceService.getWalletBalance(principal));
    }

    @Override
    public ResponseEntity<StatementListResponse> getStatements(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestParam(required = false) Integer page,
            @RequestParam(name = "per_page", required = false) Integer perPage,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {
        return ResponseEntity.ok(accountReferenceService.getStatements(principal, page, perPage, from, to));
    }

    @Override
    public ResponseEntity<DiscrepancyListResponse> getDiscrepancies(
            @AuthenticationPrincipal AuthUserPrincipal principal) {
        return ResponseEntity.ok(accountReferenceService.getDiscrepancies(principal));
    }

    @Override
    public ResponseEntity<CountryListResponse> getCountries() {
        return ResponseEntity.ok(accountReferenceService.getCountries());
    }

    @Override
    public ResponseEntity<CountryZoneListResponse> getCountryZones(
            @PathVariable("country_id") Long countryId) {
        return ResponseEntity.ok(accountReferenceService.getCountryZones(countryId));
    }

    @Override
    public ResponseEntity<PostcodeDetailsResponse> getPostcodeDetails(
            @RequestParam(required = false) String postcode) {
        return ResponseEntity.ok(accountReferenceService.getPostcodeDetails(postcode));
    }

    @Override
    public ResponseEntity<FileImportCheckResponse> checkFileImport(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @PathVariable("import_id") Long importId) {
        return ResponseEntity.ok(accountReferenceService.checkFileImport(principal, importId));
    }
}
