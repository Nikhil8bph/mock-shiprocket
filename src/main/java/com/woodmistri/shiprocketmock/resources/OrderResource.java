package com.woodmistri.shiprocketmock.resources;

import com.woodmistri.shiprocketmock.dtos.request.*;
import com.woodmistri.shiprocketmock.dtos.response.*;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Tag(name = "Orders", description = "Create, update, cancel, fulfill, map, import, list, inspect, and export orders")
public interface OrderResource {

    @Operation(summary = "Create Custom Order")
    @PostMapping("/v1/external/orders/create/adhoc")
    ResponseEntity<OrderCreateResponse> createCustomOrder(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody CreateOrderRequest request);

    @Operation(summary = "Create Channel Specific Order")
    @PostMapping("/v1/external/orders/create")
    ResponseEntity<OrderCreateResponse> createChannelOrder(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody CreateOrderRequest request);

    @Operation(summary = "Change/Update Pickup Location of Created Orders")
    @PatchMapping("/v1/external/orders/address/pickup")
    ResponseEntity<MessageResponse> updatePickupLocation(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody UpdatePickupLocationRequest request);

    @Operation(summary = "Update Customer Delivery Address")
    @PostMapping("/v1/external/orders/address/update")
    ResponseEntity<MessageResponse> updateDeliveryAddress(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody UpdateDeliveryAddressRequest request);

    @Operation(summary = "Update Order")
    @PostMapping("/v1/external/orders/update/adhoc")
    ResponseEntity<OrderUpdateResponse> updateOrder(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody CreateOrderRequest request);

    @Operation(summary = "Cancel an Order")
    @PostMapping("/v1/external/orders/cancel")
    ResponseEntity<Void> cancelOrders(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody CancelOrderRequest request);

    @Operation(summary = "Add Inventory for Ordered Product")
    @PatchMapping("/v1/external/orders/fulfill")
    ResponseEntity<List<FulfillOrderItemResponse>> fulfillOrderItems(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody FulfillOrderRequest request);

    @Operation(summary = "Map Unmapped Products")
    @PatchMapping("/v1/external/orders/mapping")
    ResponseEntity<List<MapOrderProductItemResponse>> mapOrderProducts(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody MapOrderProductsRequest request);

    @Operation(summary = "Import Orders in Bulk")
    @PostMapping(value = "/v1/external/orders/import", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE, MediaType.ALL_VALUE})
    ResponseEntity<FileImportIdResponse> importOrders(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestPart(value = "file", required = false) MultipartFile file);

    @Operation(summary = "Get All Orders")
    @GetMapping("/v1/external/orders")
    ResponseEntity<OrderListResponse> listOrders(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestParam(required = false) Integer page,
            @RequestParam(name = "per_page", required = false) Integer perPage,
            @RequestParam(required = false) String sort,
            @RequestParam(name = "sort_by", required = false) String sortBy,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) String from,
            @RequestParam(name = "updated_from", required = false) String updatedFrom,
            @RequestParam(name = "updated_to", required = false) String updatedTo,
            @RequestParam(name = "filter_by", required = false) String filterBy,
            @RequestParam(required = false) String filter,
            @RequestParam(required = false) String search,
            @RequestParam(name = "pickup_location", required = false) String pickupLocation,
            @RequestParam(name = "channel_id", required = false) Long channelId,
            @RequestParam(required = false) Integer fbs,
            @RequestParam(name = "fbs_all_orders", required = false) Integer fbsAllOrders);

    @Operation(summary = "Get Specific Order Details (Path)")
    @GetMapping("/v1/external/orders/show/{id}")
    ResponseEntity<OrderDetailResponse> getOrderDetailsByPath(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @PathVariable("id") Long id);

    @Operation(summary = "Get Specific Order Details (Query)")
    @GetMapping("/v1/external/orders/show")
    ResponseEntity<OrderDetailResponse> getOrderDetailsByQuery(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestParam("id") Long id);

    @Operation(summary = "Export Orders CSV")
    @PostMapping("/v1/external/orders/export")
    ResponseEntity<ExportOrdersResponse> exportOrders(
            @AuthenticationPrincipal AuthUserPrincipal principal);
}
