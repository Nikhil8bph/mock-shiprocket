package com.woodmistri.shiprocketmock.controller;

import com.woodmistri.shiprocketmock.dtos.request.AddPickupLocationRequest;
import com.woodmistri.shiprocketmock.dtos.request.CreateChannelRequest;
import com.woodmistri.shiprocketmock.dtos.response.AddPickupLocationResponse;
import com.woodmistri.shiprocketmock.dtos.response.ChannelListResponse;
import com.woodmistri.shiprocketmock.dtos.response.CreateChannelResponse;
import com.woodmistri.shiprocketmock.dtos.response.PickupLocationsListResponse;
import com.woodmistri.shiprocketmock.resources.PickupChannelResource;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import com.woodmistri.shiprocketmock.service.ChannelPickupService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class PickupChannelController implements PickupChannelResource {

    private final ChannelPickupService channelPickupService;

    @Override
    public ResponseEntity<PickupLocationsListResponse> getPickupLocations(
            @AuthenticationPrincipal AuthUserPrincipal principal) {
        return ResponseEntity.ok(channelPickupService.getPickupLocations(principal));
    }

    @Override
    public ResponseEntity<AddPickupLocationResponse> addPickupLocation(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody AddPickupLocationRequest request) {
        return ResponseEntity.ok(channelPickupService.addPickupLocation(principal, request));
    }

    @Override
    public ResponseEntity<ChannelListResponse> getChannels(
            @AuthenticationPrincipal AuthUserPrincipal principal) {
        return ResponseEntity.ok(channelPickupService.getChannels(principal));
    }

    @Override
    public ResponseEntity<CreateChannelResponse> createCustomChannel(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody CreateChannelRequest request) {
        return ResponseEntity.ok(channelPickupService.createCustomChannel(principal, request));
    }
}
