package com.woodmistri.shiprocketmock.service;

import com.woodmistri.shiprocketmock.dtos.common.*;
import com.woodmistri.shiprocketmock.dtos.response.*;
import com.woodmistri.shiprocketmock.exception.ResourceNotFoundException;
import com.woodmistri.shiprocketmock.exception.ValidationApiException;
import com.woodmistri.shiprocketmock.facade.*;
import com.woodmistri.shiprocketmock.mapper.ApiMapper;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import com.woodmistri.shiprocketmock.validation.ShiprocketValidation;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AccountReferenceService {

    private final AccountFacade accountFacade;
    private final ReferenceDataFacade referenceDataFacade;
    private final FileImportFacade fileImportFacade;
    private final EmailNotificationFacade emailNotificationFacade;
    private final ApiMapper apiMapper;

    @Transactional
    public WalletBalanceResponse getWalletBalance(AuthUserPrincipal principal) {
        WalletAccountDto wallet = accountFacade.getOrCreateWallet(principal.getCompanyId());
        return WalletBalanceResponse.builder()
                .data(WalletBalanceResponse.WalletData.builder()
                        .balanceAmount(wallet.getBalanceAmount().setScale(2, RoundingMode.HALF_UP).toPlainString())
                        .build())
                .build();
    }

    @Transactional(readOnly = true)
    public StatementListResponse getStatements(
            AuthUserPrincipal principal, Integer page, Integer perPage, String from, String to) {
        int pageNum = page != null && page >= 1 ? page : 1;
        int size = perPage != null && perPage >= 1 ? Math.min(perPage, 100) : 15;
        Page<WalletStatementDto> result = accountFacade.findStatements(
                principal.getCompanyId(), from, to,
                PageRequest.of(pageNum - 1, size, Sort.by(Sort.Direction.DESC, "id")));
        return StatementListResponse.builder()
                .data(result.getContent().stream().map(apiMapper::toStatementItem).toList())
                .build();
    }

    @Transactional(readOnly = true)
    public DiscrepancyListResponse getDiscrepancies(AuthUserPrincipal principal) {
        List<DiscrepancyDto> discrepancies = accountFacade.findDiscrepancies(principal.getCompanyId());
        return DiscrepancyListResponse.builder()
                .status(200)
                .data(discrepancies.stream().map(apiMapper::toDiscrepancyItem).toList())
                .upperFoldText("Weight Discrepancies Summary")
                .lowerFildText("Raise disputes within 7 days of discrepancy notification.")
                .build();
    }

    @Transactional(readOnly = true)
    public CountryListResponse getCountries() {
        List<CountryDto> countries = referenceDataFacade.findAllCountries();
        return CountryListResponse.builder()
                .status(200)
                .data(countries.stream().map(apiMapper::toCountryItem).toList())
                .build();
    }

    @Transactional(readOnly = true)
    public CountryZoneListResponse getCountryZones(Long countryId) {
        List<CountryZoneDto> zones = referenceDataFacade.findZonesByCountryId(countryId);
        List<CountryZoneListResponse.ZoneItem> items = zones.isEmpty()
                ? List.of(CountryZoneListResponse.ZoneItem.builder().name("None").build())
                : zones.stream().map(apiMapper::toZoneItem).toList();
        return CountryZoneListResponse.builder()
                .status(200)
                .data(items)
                .build();
    }

    @Transactional(readOnly = true)
    public PostcodeDetailsResponse getPostcodeDetails(String postcode) {
        String trimmed = postcode == null ? "" : postcode.trim();
        PostcodeLocalityDto dto = !trimmed.isEmpty()
                ? referenceDataFacade.findByPostcode(trimmed)
                        .orElseThrow(() -> new com.woodmistri.shiprocketmock.exception.ForbiddenApiException(
                                "Mapped City-State details not found for " + trimmed))
                : null;
        if (dto == null) {
            throw new com.woodmistri.shiprocketmock.exception.ForbiddenApiException(
                    "Mapped City-State details not found for " + trimmed);
        }
        return apiMapper.toPostcodeDetailsResponse(dto);
    }

    @Transactional(readOnly = true)
    public FileImportCheckResponse checkFileImport(AuthUserPrincipal principal, Long importId) {
        FileImportDto dto = fileImportFacade.findByCompanyIdAndId(principal.getCompanyId(), importId)
                .orElseThrow(() -> new ResourceNotFoundException("File import record not found: " + importId));
        return FileImportCheckResponse.builder()
                .data(FileImportCheckResponse.FileImportData.builder()
                        .status(dto.getStatus())
                        .message(dto.getMessage())
                        .build())
                .build();
    }

    @Transactional(readOnly = true)
    public SandboxEmailLogResponse getEmailLogs(Integer page, Integer perPage) {
        int pageNum = page != null && page >= 1 ? page : 1;
        int size = perPage != null && perPage >= 1 ? Math.min(perPage, 100) : 20;
        Page<EmailNotificationDto> result = emailNotificationFacade.findAll(PageRequest.of(pageNum - 1, size));
        return SandboxEmailLogResponse.builder()
                .data(result.getContent().stream().map(apiMapper::toEmailItem).toList())
                .meta(OrderService.buildPagination(result, pageNum, size))
                .build();
    }
}
