package com.woodmistri.shiprocketmock.controller;

import com.woodmistri.shiprocketmock.dtos.request.CreateExchangeOrderRequest;
import com.woodmistri.shiprocketmock.dtos.request.CreateReturnOrderRequest;
import com.woodmistri.shiprocketmock.dtos.request.UpdateReturnOrderRequest;
import com.woodmistri.shiprocketmock.dtos.response.ExchangeOrderResponse;
import com.woodmistri.shiprocketmock.dtos.response.OrderCreateResponse;
import com.woodmistri.shiprocketmock.dtos.response.OrderListResponse;
import com.woodmistri.shiprocketmock.dtos.response.UpdateReturnOrderResponse;
import com.woodmistri.shiprocketmock.resources.ReturnExchangeResource;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import com.woodmistri.shiprocketmock.service.ReturnExchangeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ReturnExchangeController implements ReturnExchangeResource {

    private final ReturnExchangeService returnExchangeService;

    @Override
    public ResponseEntity<OrderCreateResponse> createReturnOrder(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody CreateReturnOrderRequest request) {
        return ResponseEntity.ok(returnExchangeService.createReturnOrder(principal, request));
    }

    @Override
    public ResponseEntity<ExchangeOrderResponse> createExchangeOrder(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody CreateExchangeOrderRequest request) {
        return ResponseEntity.ok(returnExchangeService.createExchangeOrder(principal, request));
    }

    @Override
    public ResponseEntity<UpdateReturnOrderResponse> updateReturnOrder(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody UpdateReturnOrderRequest request) {
        return ResponseEntity.ok(returnExchangeService.updateReturnOrder(principal, request));
    }

    @Override
    public ResponseEntity<OrderListResponse> getAllReturnOrders(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestParam(required = false) Integer page,
            @RequestParam(name = "per_page", required = false) Integer perPage,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {
        return ResponseEntity.ok(returnExchangeService.getAllReturnOrders(principal, page, perPage, from, to));
    }
}
