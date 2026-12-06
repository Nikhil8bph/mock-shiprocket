package com.woodmistri.shiprocketmock.resources;

import com.woodmistri.shiprocketmock.dtos.request.CreateExchangeOrderRequest;
import com.woodmistri.shiprocketmock.dtos.request.CreateReturnOrderRequest;
import com.woodmistri.shiprocketmock.dtos.request.UpdateReturnOrderRequest;
import com.woodmistri.shiprocketmock.dtos.response.ExchangeOrderResponse;
import com.woodmistri.shiprocketmock.dtos.response.OrderCreateResponse;
import com.woodmistri.shiprocketmock.dtos.response.OrderListResponse;
import com.woodmistri.shiprocketmock.dtos.response.UpdateReturnOrderResponse;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@Tag(name = "Return & Exchange Orders", description = "Create return/exchange orders, update returns, and list return orders")
public interface ReturnExchangeResource {

    @Operation(summary = "Create a Return Order")
    @PostMapping("/v1/external/orders/create/return")
    ResponseEntity<OrderCreateResponse> createReturnOrder(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody CreateReturnOrderRequest request);

    @Operation(summary = "Create Exchange Order")
    @PostMapping("/v1/external/orders/create/exchange")
    ResponseEntity<ExchangeOrderResponse> createExchangeOrder(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody CreateExchangeOrderRequest request);

    @Operation(summary = "Update Return Order")
    @PostMapping("/v1/external/orders/edit")
    ResponseEntity<UpdateReturnOrderResponse> updateReturnOrder(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody UpdateReturnOrderRequest request);

    @Operation(summary = "Get All Return Orders")
    @GetMapping("/v1/external/orders/processing/return")
    ResponseEntity<OrderListResponse> getAllReturnOrders(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestParam(required = false) Integer page,
            @RequestParam(name = "per_page", required = false) Integer perPage,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to);
}
