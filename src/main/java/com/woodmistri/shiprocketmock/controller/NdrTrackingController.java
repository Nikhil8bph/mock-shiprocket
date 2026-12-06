package com.woodmistri.shiprocketmock.controller;

import com.woodmistri.shiprocketmock.dtos.request.NdrActionRequest;
import com.woodmistri.shiprocketmock.dtos.request.TrackMultipleAwbsRequest;
import com.woodmistri.shiprocketmock.dtos.response.NdrActionResponse;
import com.woodmistri.shiprocketmock.dtos.response.NdrListResponse;
import com.woodmistri.shiprocketmock.dtos.response.TrackingResponse;
import com.woodmistri.shiprocketmock.resources.NdrTrackingResource;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import com.woodmistri.shiprocketmock.service.NdrTrackingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class NdrTrackingController implements NdrTrackingResource {

    private final NdrTrackingService ndrTrackingService;

    @Override
    public ResponseEntity<NdrListResponse> getAllNdrs(
            @RequestParam(required = false) Integer page,
            @RequestParam(name = "per_page", required = false) Integer perPage,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {
        return ResponseEntity.ok(ndrTrackingService.getAllNdrs(page, perPage, search, from, to));
    }

    @Override
    public ResponseEntity<NdrListResponse> getNdrByAwb(@PathVariable("awb") String awb) {
        return ResponseEntity.ok(ndrTrackingService.getNdrByAwb(awb));
    }

    @Override
    public ResponseEntity<NdrActionResponse> actionNdr(
            @PathVariable("awb") String awb,
            @RequestBody NdrActionRequest request) {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(ndrTrackingService.actionNdr(awb, request));
    }

    @Override
    public ResponseEntity<TrackingResponse> trackByAwb(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @PathVariable("awb_code") String awbCode) {
        return ResponseEntity.ok(ndrTrackingService.trackByAwb(principal, awbCode));
    }

    @Override
    public ResponseEntity<Map<String, TrackingResponse>> trackMultipleAwbs(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody TrackMultipleAwbsRequest request) {
        return ResponseEntity.ok(ndrTrackingService.trackMultipleAwbs(principal, request));
    }

    @Override
    public ResponseEntity<TrackingResponse> trackByShipmentId(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @PathVariable("shipment_id") Long shipmentId) {
        return ResponseEntity.ok(ndrTrackingService.trackByShipmentId(principal, shipmentId));
    }

    @Override
    public ResponseEntity<List<TrackingResponse>> trackByOrderId(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestParam("order_id") String orderId,
            @RequestParam(name = "channel_id", required = false) Long channelId) {
        return ResponseEntity.ok(ndrTrackingService.trackByOrderId(principal, orderId, channelId));
    }
}
