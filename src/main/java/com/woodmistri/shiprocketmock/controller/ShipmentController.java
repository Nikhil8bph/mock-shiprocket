package com.woodmistri.shiprocketmock.controller;

import com.woodmistri.shiprocketmock.dtos.request.CancelShipmentRequest;
import com.woodmistri.shiprocketmock.dtos.request.CreateOrderRequest;
import com.woodmistri.shiprocketmock.dtos.request.CreateReturnOrderRequest;
import com.woodmistri.shiprocketmock.dtos.response.MessageResponse;
import com.woodmistri.shiprocketmock.dtos.response.ShipmentDetailResponse;
import com.woodmistri.shiprocketmock.dtos.response.WrapperShipmentResponse;
import com.woodmistri.shiprocketmock.resources.ShipmentResource;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import com.woodmistri.shiprocketmock.service.ShipmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ShipmentController implements ShipmentResource {

    private final ShipmentService shipmentService;

    @Override
    public ResponseEntity<Object> listOrGetShipments(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) Integer page,
            @RequestParam(name = "per_page", required = false) Integer perPage,
            @RequestParam(required = false) String sort,
            @RequestParam(name = "sort_by", required = false) String sortBy,
            @RequestParam(name = "filter_by", required = false) String filterBy,
            @RequestParam(required = false) String filter) {
        if (id != null) {
            return ResponseEntity.ok(shipmentService.getShipmentDetails(principal, id));
        }
        return ResponseEntity.ok(shipmentService.listShipments(principal, page, perPage, sort, sortBy, filterBy, filter));
    }

    @Override
    public ResponseEntity<ShipmentDetailResponse> getShipmentDetails(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @PathVariable("id") Long id) {
        return ResponseEntity.ok(shipmentService.getShipmentDetails(principal, id));
    }

    @Override
    public ResponseEntity<MessageResponse> cancelShipments(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody CancelShipmentRequest request) {
        return ResponseEntity.ok(shipmentService.cancelShipments(principal, request));
    }

    @Override
    public ResponseEntity<WrapperShipmentResponse> forwardWrapper(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody CreateOrderRequest request) {
        return ResponseEntity.ok(shipmentService.forwardWrapper(principal, request));
    }

    @Override
    public ResponseEntity<WrapperShipmentResponse> returnWrapper(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody CreateReturnOrderRequest request) {
        return ResponseEntity.ok(shipmentService.returnWrapper(principal, request));
    }
}
