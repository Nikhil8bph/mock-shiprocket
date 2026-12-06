package com.woodmistri.shiprocketmock.resources;

import com.woodmistri.shiprocketmock.dtos.request.AssignAwbRequest;
import com.woodmistri.shiprocketmock.dtos.request.BlockedPincodeUploadRequest;
import com.woodmistri.shiprocketmock.dtos.request.PickupRequest;
import com.woodmistri.shiprocketmock.dtos.response.*;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

@Tag(name = "Couriers", description = "Courier listing, serviceability, AWB assignment, pickup generation, and blocked pincodes")
public interface CourierResource {

    @Operation(summary = "Generate AWB for Shipment")
    @PostMapping("/v1/external/courier/assign/awb")
    ResponseEntity<AssignAwbResponse> assignAwb(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody AssignAwbRequest request);

    @Operation(summary = "List of Couriers")
    @GetMapping("/v1/external/courier/courierListWithCounts")
    ResponseEntity<CourierListResponse> listCouriers(
            @RequestParam(required = false) String type);

    @Operation(summary = "Check Courier Serviceability")
    @GetMapping({"/v1/external/courier/serviceability", "/v1/external/courier/serviceability/"})
    ResponseEntity<Object> checkServiceability(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestParam(name = "pickup_postcode", required = false) String pickupPostcode,
            @RequestParam(name = "delivery_postcode", required = false) String deliveryPostcode,
            @RequestParam(name = "order_id", required = false) Long orderId,
            @RequestParam(required = false) Integer cod,
            @RequestParam(required = false) Double weight,
            @RequestParam(required = false) Double length,
            @RequestParam(required = false) Double breadth,
            @RequestParam(required = false) Double height,
            @RequestParam(name = "declared_value", required = false) BigDecimal declaredValue,
            @RequestParam(required = false) String mode,
            @RequestParam(name = "is_return", required = false) Integer isReturn,
            @RequestParam(name = "couriers_type", required = false) Integer couriersType,
            @RequestParam(name = "only_local", required = false) Integer onlyLocal,
            @RequestParam(name = "qc_check", required = false) Integer qcCheck,
            @RequestParam(name = "is_new_hyperlocal", required = false) Integer isNewHyperlocal,
            @RequestParam(name = "lat_from", required = false) String latFrom,
            @RequestParam(name = "long_from", required = false) String longFrom,
            @RequestParam(name = "lat_to", required = false) String latTo,
            @RequestParam(name = "long_to", required = false) String longTo);

    @Operation(summary = "Request for Shipment Pickup")
    @PostMapping("/v1/external/courier/generate/pickup")
    ResponseEntity<PickupGenerateResponse> generatePickup(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody PickupRequest request);

    @Operation(summary = "Upload Blocked Pincodes")
    @PostMapping("/v1/external/blocked-pincodes/upload")
    ResponseEntity<MessageResponse> uploadBlockedPincodes(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody BlockedPincodeUploadRequest request);

    @Operation(summary = "Get Blocked Pincodes")
    @GetMapping("/v1/external/block-pincodes/get")
    ResponseEntity<Object> getBlockedPincodes(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestParam(name = "is_download", required = false) Integer isDownload,
            @RequestParam(required = false) String search,
            @RequestParam(name = "per_page", required = false) Integer perPage,
            @RequestParam(name = "current_page", required = false) Integer currentPage);
}
