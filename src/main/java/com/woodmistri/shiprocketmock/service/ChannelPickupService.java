package com.woodmistri.shiprocketmock.service;

import com.woodmistri.shiprocketmock.dtos.common.ApiUserDto;
import com.woodmistri.shiprocketmock.dtos.common.ChannelDto;
import com.woodmistri.shiprocketmock.dtos.common.PickupLocationDto;
import com.woodmistri.shiprocketmock.dtos.request.AddPickupLocationRequest;
import com.woodmistri.shiprocketmock.dtos.request.CreateChannelRequest;
import com.woodmistri.shiprocketmock.dtos.response.*;
import com.woodmistri.shiprocketmock.exception.ForbiddenApiException;
import com.woodmistri.shiprocketmock.exception.ValidationApiException;
import com.woodmistri.shiprocketmock.facade.AuthFacade;
import com.woodmistri.shiprocketmock.facade.ChannelFacade;
import com.woodmistri.shiprocketmock.facade.PickupLocationFacade;
import com.woodmistri.shiprocketmock.mapper.ApiMapper;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import com.woodmistri.shiprocketmock.util.SandboxUtils;
import com.woodmistri.shiprocketmock.validation.ShiprocketValidation;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ChannelPickupService {

    private final ChannelFacade channelFacade;
    private final PickupLocationFacade pickupLocationFacade;
    private final AuthFacade authFacade;
    private final ApiMapper apiMapper;

    @Transactional(readOnly = true)
    public ChannelListResponse getChannels(AuthUserPrincipal principal) {
        List<ChannelDto> channels = channelFacade.findByCompanyId(principal.getCompanyId());
        List<ChannelListResponse.ChannelItem> items = channels.stream()
                .map(c -> ChannelListResponse.ChannelItem.builder()
                        .id(c.getId())
                        .name(c.getName())
                        .status("ACTIVE".equalsIgnoreCase(c.getStatus()) ? "Active" : c.getStatus())
                        .connectionResponse(null)
                        .channelUpdatedAt(SandboxUtils.formatDisplay(c.getUpdatedAt()))
                        .statusCode(c.getStatusCode())
                        .settings(Map.of("dimensions", "0x0x0", "weight", 0, "order_status", ""))
                        .auth(Collections.emptyList())
                        .connection(1)
                        .ordersSync(0)
                        .inventorySync(0)
                        .catalogSync(0)
                        .ordersSyncedOn("Not Available")
                        .inventorySyncedOn("Not Available")
                        .baseChannelCode(c.getBaseChannelCode())
                        .baseChannel(ChannelListResponse.BaseChannel.builder()
                                .id(1)
                                .name(c.getBaseChannelName())
                                .code(c.getBaseChannelCode())
                                .type("Custom")
                                .logo("")
                                .description("Custom Manual Channel")
                                .build())
                        .catalogSyncedOn("Not Available")
                        .brandName(c.getBrandName())
                        .orderStatusMapper("")
                        .paymentStatusMapper("")
                        .brandLogo("")
                        .build())
                .toList();
        return ChannelListResponse.builder().data(items).build();
    }

    @Transactional
    public CreateChannelResponse createCustomChannel(AuthUserPrincipal principal, CreateChannelRequest req) {
        Long companyId = principal.getCompanyId();
        boolean allowed = authFacade.findUserByEmail(principal.getEmail())
                .map(ApiUserDto::isChannelCreationAllowed)
                .orElse(true);
        if (!allowed) {
            throw new ForbiddenApiException("Channel Creation by API is not enabled for this account.");
        }

        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        String name = req != null ? SandboxUtils.safeString(req.getName()) : null;
        ShiprocketValidation.requireNonBlank(name, "name", errors);
        if (name != null && name.length() > 12) {
            errors.put("name", List.of("The name may not be greater than 12 characters."));
        }
        String brandName = req != null ? SandboxUtils.safeString(req.getBrandName()) : null;
        if (brandName != null && brandName.length() > 50) {
            errors.put("brand_name", List.of("The brand name may not be greater than 50 characters."));
        }
        ShiprocketValidation.throwIfAny(errors);

        if (channelFacade.existsByCompanyIdAndName(companyId, name)) {
            throw new ValidationApiException("Channel name already exists",
                    Map.of("name", List.of("A channel with name '" + name + "' already exists.")));
        }

        ChannelDto dto = apiMapper.toChannelDto(req);
        dto.setCompanyId(companyId);
        dto.setName(name);
        dto.setBrandName(brandName != null ? brandName : principal.getCompanyName());
        dto.setBaseChannelCode("CS");
        dto.setBaseChannelName("MANUAL");
        dto.setStatusCode(1);
        dto.setStatus("Active");
        ChannelDto saved = channelFacade.save(dto);

        return CreateChannelResponse.builder()
                .channelId(saved.getId())
                .name(saved.getName())
                .brandName(saved.getBrandName())
                .baseChannelCode("CUSTOM")
                .status(saved.getStatusCode())
                .companyId(saved.getCompanyId())
                .createdAt(SandboxUtils.formatSql(saved.getCreatedAt()))
                .build();
    }

    @Transactional(readOnly = true)
    public PickupLocationsListResponse getPickupLocations(AuthUserPrincipal principal) {
        Long companyId = principal.getCompanyId();
        List<PickupLocationDto> locations = pickupLocationFacade.findByCompanyId(companyId);
        List<PickupLocationsListResponse.ShippingAddressItem> items = locations.stream()
                .map(l -> PickupLocationsListResponse.ShippingAddressItem.builder()
                        .id(l.getId())
                        .pickupLocation(l.getPickupLocation())
                        .pickupCode(l.getPickupCode())
                        .addressType(l.getAddressType())
                        .address(l.getAddress())
                        .address2(SandboxUtils.nonNullOrEmpty(l.getAddress2()))
                        .city(l.getCity())
                        .state(l.getState())
                        .country(l.getCountry())
                        .pinCode(l.getPinCode())
                        .email(l.getEmail())
                        .phone(l.getPhone())
                        .name(l.getName())
                        .companyId(l.getCompanyId())
                        .gstin(SandboxUtils.nonNullOrEmpty(l.getGstin()))
                        .vendorName(l.getVendorName())
                        .status(l.getStatus())
                        .phoneVerified(l.getPhoneVerified())
                        .lat(SandboxUtils.nonNullOrEmpty(l.getLat()))
                        .lng(SandboxUtils.nonNullOrEmpty(l.getLng()))
                        .alternatePhone(SandboxUtils.nonNullOrEmpty(l.getAlternatePhone()))
                        .rtoAddressId(l.getRtoAddressId())
                        .isPrimaryLocation(l.getIsPrimaryLocation())
                        .build())
                .toList();

        return PickupLocationsListResponse.builder()
                .data(PickupLocationsListResponse.PickupLocationsData.builder()
                        .shippingAddress(items)
                        .allowMore("true")
                        .isBlackboxSeller(false)
                        .companyName(principal.getCompanyName())
                        .recentAddresses(Collections.emptyList())
                        .build())
                .build();
    }

    @Transactional
    public AddPickupLocationResponse addPickupLocation(AuthUserPrincipal principal, AddPickupLocationRequest req) {
        Long companyId = principal.getCompanyId();
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        ShiprocketValidation.requireNonBlank(req != null ? req.getPickupLocation() : null, "pickup_location", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getName() : null, "name", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getEmail() : null, "email", errors);
        ShiprocketValidation.requireNonNull(req != null ? req.getPhone() : null, "phone", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getAddress() : null, "address", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getCity() : null, "city", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getState() : null, "state", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getCountry() : null, "country", errors);
        ShiprocketValidation.requireNonNull(req != null ? req.getPinCode() : null, "pin_code", errors);
        if (req != null && req.getPickupLocation() != null && req.getPickupLocation().trim().length() > 36) {
            errors.put("pickup_location", List.of("The pickup location may not be greater than 36 characters."));
        }
        ShiprocketValidation.throwIfAny(errors);

        if (pickupLocationFacade.findByCompanyIdAndName(companyId, req.getPickupLocation().trim()).isPresent()) {
            throw new ValidationApiException("Pickup location already exists",
                    Map.of("pickup_location", List.of("Pickup location '" + req.getPickupLocation() + "' already exists.")));
        }

        PickupLocationDto dto = apiMapper.toPickupLocationDto(req);
        dto.setCompanyId(companyId);
        PickupLocationDto saved = pickupLocationFacade.save(dto);

        return AddPickupLocationResponse.builder()
                .success(true)
                .pickupId(saved.getId())
                .companyName(principal.getCompanyName())
                .fullName(saved.getName())
                .address(AddPickupLocationResponse.CreatedAddress.builder()
                        .id(saved.getId())
                        .companyId(saved.getCompanyId())
                        .pickupCode(saved.getPickupCode())
                        .pickupLocation(saved.getPickupLocation())
                        .address(saved.getAddress())
                        .address2(SandboxUtils.nonNullOrEmpty(saved.getAddress2()))
                        .addressType(saved.getAddressType())
                        .city(saved.getCity())
                        .state(saved.getState())
                        .country(saved.getCountry())
                        .gstin(SandboxUtils.nonNullOrEmpty(saved.getGstin()))
                        .pinCode(saved.getPinCode())
                        .phone(saved.getPhone())
                        .email(saved.getEmail())
                        .name(saved.getName())
                        .alternatePhone(SandboxUtils.nonNullOrEmpty(saved.getAlternatePhone()))
                        .lat(SandboxUtils.nonNullOrEmpty(saved.getLat()))
                        .lng(SandboxUtils.nonNullOrEmpty(saved.getLng()))
                        .status(saved.getStatus())
                        .phoneVerified(saved.getPhoneVerified())
                        .rtoAddressId(saved.getRtoAddressId())
                        .extraInfo("{\"source\":3}")
                        .createdAt(SandboxUtils.formatSql(saved.getCreatedAt()))
                        .updatedAt(SandboxUtils.formatSql(saved.getUpdatedAt()))
                        .build())
                .build();
    }
}
