package com.woodmistri.shiprocketmock.controller;

import com.woodmistri.shiprocketmock.dtos.request.*;
import com.woodmistri.shiprocketmock.dtos.response.*;
import com.woodmistri.shiprocketmock.resources.OrderResource;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import com.woodmistri.shiprocketmock.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class OrderController implements OrderResource {

    private final OrderService orderService;

    @Override
    public ResponseEntity<OrderCreateResponse> createCustomOrder(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody CreateOrderRequest request) {
        return ResponseEntity.ok(orderService.createCustomOrder(principal, request));
    }

    @Override
    public ResponseEntity<OrderCreateResponse> createChannelOrder(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody CreateOrderRequest request) {
        return ResponseEntity.ok(orderService.createChannelOrder(principal, request));
    }

    @Override
    public ResponseEntity<MessageResponse> updatePickupLocation(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody UpdatePickupLocationRequest request) {
        return ResponseEntity.ok(orderService.updatePickupLocation(principal, request));
    }

    @Override
    public ResponseEntity<MessageResponse> updateDeliveryAddress(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody UpdateDeliveryAddressRequest request) {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(orderService.updateDeliveryAddress(principal, request));
    }

    @Override
    public ResponseEntity<OrderUpdateResponse> updateOrder(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody CreateOrderRequest request) {
        return ResponseEntity.ok(orderService.updateOrder(principal, request));
    }

    @Override
    public ResponseEntity<Void> cancelOrders(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody CancelOrderRequest request) {
        orderService.cancelOrders(principal, request);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<List<FulfillOrderItemResponse>> fulfillOrderItems(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody FulfillOrderRequest request) {
        return ResponseEntity.ok(orderService.fulfillOrderItems(principal, request));
    }

    @Override
    public ResponseEntity<List<MapOrderProductItemResponse>> mapOrderProducts(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody MapOrderProductsRequest request) {
        return ResponseEntity.ok(orderService.mapOrderProducts(principal, request));
    }

    @Override
    public ResponseEntity<FileImportIdResponse> importOrders(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        return ResponseEntity.ok(orderService.importOrders(principal, file));
    }

    @Override
    public ResponseEntity<OrderListResponse> listOrders(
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
            @RequestParam(name = "fbs_all_orders", required = false) Integer fbsAllOrders) {
        return ResponseEntity.ok(orderService.listOrders(
                principal, page, perPage, sort, sortBy, to, from, updatedFrom, updatedTo,
                filterBy, filter, search, pickupLocation, channelId, fbs, fbsAllOrders));
    }

    @Override
    public ResponseEntity<OrderDetailResponse> getOrderDetailsByPath(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @PathVariable("id") Long id) {
        return ResponseEntity.ok(orderService.getOrderDetails(principal, id));
    }

    @Override
    public ResponseEntity<OrderDetailResponse> getOrderDetailsByQuery(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestParam("id") Long id) {
        return ResponseEntity.ok(orderService.getOrderDetails(principal, id));
    }

    @Override
    public ResponseEntity<ExportOrdersResponse> exportOrders(
            @AuthenticationPrincipal AuthUserPrincipal principal) {
        return ResponseEntity.ok(orderService.exportOrders(principal));
    }
}
