package com.woodmistri.shiprocketmock.resources;

import com.woodmistri.shiprocketmock.dtos.response.*;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Tag(name = "Account, Reference & Imports", description = "Wallet balance, statements, discrepancies, countries/zones/postcodes, and file import status")
public interface AccountReferenceResource {

    @Operation(summary = "Get Wallet Balance")
    @GetMapping("/v1/external/account/details/wallet-balance")
    ResponseEntity<WalletBalanceResponse> getWalletBalance(
            @AuthenticationPrincipal AuthUserPrincipal principal);

    @Operation(summary = "Get Statement Details")
    @GetMapping("/v1/external/account/details/statement")
    ResponseEntity<StatementListResponse> getStatements(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestParam(required = false) Integer page,
            @RequestParam(name = "per_page", required = false) Integer perPage,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to);

    @Operation(summary = "Get Discrepancy Data")
    @GetMapping("/v1/external/billing/discrepancy")
    ResponseEntity<DiscrepancyListResponse> getDiscrepancies(
            @AuthenticationPrincipal AuthUserPrincipal principal);

    @Operation(summary = "Get Country Codes")
    @GetMapping("/v1/external/countries")
    ResponseEntity<CountryListResponse> getCountries();

    @Operation(summary = "Get All Zones")
    @GetMapping("/v1/external/countries/show/{country_id}")
    ResponseEntity<CountryZoneListResponse> getCountryZones(
            @PathVariable("country_id") Long countryId);

    @Operation(summary = "Get Locality Details")
    @GetMapping("/v1/external/open/postcode/details")
    ResponseEntity<PostcodeDetailsResponse> getPostcodeDetails(
            @RequestParam(required = false) String postcode);

    @Operation(summary = "Get File Import Results")
    @GetMapping("/v1/external/errors/{import_id}/check")
    ResponseEntity<FileImportCheckResponse> checkFileImport(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @PathVariable("import_id") Long importId);
}
