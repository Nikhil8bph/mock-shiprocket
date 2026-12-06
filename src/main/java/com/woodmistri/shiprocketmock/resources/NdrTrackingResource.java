package com.woodmistri.shiprocketmock.resources;

import com.woodmistri.shiprocketmock.dtos.request.NdrActionRequest;
import com.woodmistri.shiprocketmock.dtos.request.TrackMultipleAwbsRequest;
import com.woodmistri.shiprocketmock.dtos.response.NdrActionResponse;
import com.woodmistri.shiprocketmock.dtos.response.NdrListResponse;
import com.woodmistri.shiprocketmock.dtos.response.TrackingResponse;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "NDR & Tracking", description = "Non-Delivery Report actions and AWB/shipment/order tracking")
public interface NdrTrackingResource {

    @Operation(summary = "Get All NDR Shipments")
    @GetMapping("/v1/external/ndr/all")
    ResponseEntity<NdrListResponse> getAllNdrs(
            @RequestParam(required = false) Integer page,
            @RequestParam(name = "per_page", required = false) Integer perPage,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to);

    @Operation(summary = "Get Specific NDR Shipment Details")
    @GetMapping("/v1/external/ndr/{awb}")
    ResponseEntity<NdrListResponse> getNdrByAwb(@PathVariable("awb") String awb);

    @Operation(summary = "Action NDR")
    @PostMapping("/v1/external/ndr/{awb}/action")
    ResponseEntity<NdrActionResponse> actionNdr(
            @PathVariable("awb") String awb,
            @RequestBody NdrActionRequest request);

    @Operation(summary = "Get Tracking through AWB")
    @GetMapping("/v1/external/courier/track/awb/{awb_code}")
    ResponseEntity<TrackingResponse> trackByAwb(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @PathVariable("awb_code") String awbCode);

    @Operation(summary = "Get Tracking Data for Multiple AWBs")
    @PostMapping("/v1/external/courier/track/awbs")
    ResponseEntity<Map<String, TrackingResponse>> trackMultipleAwbs(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody TrackMultipleAwbsRequest request);

    @Operation(summary = "Get Tracking through Shipment ID")
    @GetMapping("/v1/external/courier/track/shipment/{shipment_id}")
    ResponseEntity<TrackingResponse> trackByShipmentId(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @PathVariable("shipment_id") Long shipmentId);

    @Operation(summary = "Get Tracking Data through Order ID")
    @GetMapping("/v1/external/courier/track")
    ResponseEntity<List<TrackingResponse>> trackByOrderId(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestParam("order_id") String orderId,
            @RequestParam(name = "channel_id", required = false) Long channelId);
}
