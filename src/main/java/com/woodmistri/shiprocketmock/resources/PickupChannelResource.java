package com.woodmistri.shiprocketmock.resources;

import com.woodmistri.shiprocketmock.dtos.request.AddPickupLocationRequest;
import com.woodmistri.shiprocketmock.dtos.request.CreateChannelRequest;
import com.woodmistri.shiprocketmock.dtos.response.AddPickupLocationResponse;
import com.woodmistri.shiprocketmock.dtos.response.ChannelListResponse;
import com.woodmistri.shiprocketmock.dtos.response.CreateChannelResponse;
import com.woodmistri.shiprocketmock.dtos.response.PickupLocationsListResponse;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(name = "Pickup Addresses & Channels", description = "Manage pickup locations and integrated sales channels")
public interface PickupChannelResource {

    @Operation(summary = "Get All Pickup Locations")
    @GetMapping("/v1/external/settings/company/pickup")
    ResponseEntity<PickupLocationsListResponse> getPickupLocations(
            @AuthenticationPrincipal AuthUserPrincipal principal);

    @Operation(summary = "Add a New Pickup Location")
    @PostMapping("/v1/external/settings/company/addpickup")
    ResponseEntity<AddPickupLocationResponse> addPickupLocation(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody AddPickupLocationRequest request);

    @Operation(summary = "Get Integrated Channel Details")
    @GetMapping("/v1/external/channels")
    ResponseEntity<ChannelListResponse> getChannels(
            @AuthenticationPrincipal AuthUserPrincipal principal);

    @Operation(summary = "Create Custom Channel")
    @PostMapping("/v1/external/channels")
    ResponseEntity<CreateChannelResponse> createCustomChannel(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody CreateChannelRequest request);
}
