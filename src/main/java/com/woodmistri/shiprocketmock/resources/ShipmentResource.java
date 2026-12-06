package com.woodmistri.shiprocketmock.resources;

import com.woodmistri.shiprocketmock.dtos.request.CancelShipmentRequest;
import com.woodmistri.shiprocketmock.dtos.request.CreateOrderRequest;
import com.woodmistri.shiprocketmock.dtos.request.CreateReturnOrderRequest;
import com.woodmistri.shiprocketmock.dtos.response.MessageResponse;
import com.woodmistri.shiprocketmock.dtos.response.ShipmentDetailResponse;
import com.woodmistri.shiprocketmock.dtos.response.WrapperShipmentResponse;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Shipments & Wrapper APIs", description = "Shipment listing, details, AWB cancellation, and forward/return one-click wrappers")
public interface ShipmentResource {

    @Operation(summary = "Get All Shipments or Single Shipment by Query ?id=")
    @GetMapping("/v1/external/shipments")
    ResponseEntity<Object> listOrGetShipments(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) Integer page,
            @RequestParam(name = "per_page", required = false) Integer perPage,
            @RequestParam(required = false) String sort,
            @RequestParam(name = "sort_by", required = false) String sortBy,
            @RequestParam(name = "filter_by", required = false) String filterBy,
            @RequestParam(required = false) String filter);

    @Operation(summary = "Get Details of Specific Shipment")
    @GetMapping("/v1/external/shipments/{id}")
    ResponseEntity<ShipmentDetailResponse> getShipmentDetails(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @PathVariable("id") Long id);

    @Operation(summary = "Cancel a Shipment by AWBs")
    @PostMapping("/v1/external/orders/cancel/shipment/awbs")
    ResponseEntity<MessageResponse> cancelShipments(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody CancelShipmentRequest request);

    @Operation(summary = "Wrapper API - Forward Shipment")
    @PostMapping("/v1/external/shipments/create/forward-shipment")
    ResponseEntity<WrapperShipmentResponse> forwardWrapper(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody CreateOrderRequest request);

    @Operation(summary = "Wrapper API - Return Shipment")
    @PostMapping("/v1/external/shipments/create/return-shipment")
    ResponseEntity<WrapperShipmentResponse> returnWrapper(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody CreateReturnOrderRequest request);
}
