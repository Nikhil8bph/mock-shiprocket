package com.woodmistri.shiprocketmock.controller;

import com.woodmistri.shiprocketmock.dtos.request.CreateProductRequest;
import com.woodmistri.shiprocketmock.dtos.request.LinkListingRequest;
import com.woodmistri.shiprocketmock.dtos.request.QcProductUpdateRequest;
import com.woodmistri.shiprocketmock.dtos.request.UpdateInventoryRequest;
import com.woodmistri.shiprocketmock.dtos.response.*;
import com.woodmistri.shiprocketmock.resources.ProductListingInventoryResource;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import com.woodmistri.shiprocketmock.service.CatalogInventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
public class ProductListingInventoryController implements ProductListingInventoryResource {

    private final CatalogInventoryService catalogInventoryService;

    @Override
    public ResponseEntity<ProductListResponse> getAllProducts(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestParam(required = false) Integer page,
            @RequestParam(name = "per_page", required = false) Integer perPage,
            @RequestParam(required = false) String sort,
            @RequestParam(name = "sort_by", required = false) String sortBy,
            @RequestParam(name = "filter_by", required = false) String filterBy,
            @RequestParam(required = false) String filter) {
        return ResponseEntity.ok(catalogInventoryService.getAllProducts(
                principal, page, perPage, sort, sortBy, filterBy, filter));
    }

    @Override
    public ResponseEntity<ProductDetailResponse> getProductDetails(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @PathVariable("product_id") Long productId) {
        return ResponseEntity.ok(catalogInventoryService.getProductDetails(principal, productId));
    }

    @Override
    public ResponseEntity<ProductDetailResponse> addProduct(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody CreateProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogInventoryService.addProduct(principal, request));
    }

    @Override
    public ResponseEntity<MessageResponse> convertToQcProduct(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @PathVariable("productID") Long productId,
            @RequestBody QcProductUpdateRequest request) {
        return ResponseEntity.ok(catalogInventoryService.convertToQcProduct(principal, productId, request));
    }

    @Override
    public ResponseEntity<FileImportIdResponse> bulkImportProducts(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        return ResponseEntity.ok(catalogInventoryService.bulkImportProducts(principal, file));
    }

    @Override
    public ResponseEntity<String> getSampleCsv() {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"product_sample.csv\"")
                .body(catalogInventoryService.getProductSampleCsv());
    }

    @Override
    public ResponseEntity<ListingListResponse> getAllListings(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestParam(required = false) Integer page,
            @RequestParam(name = "per_page", required = false) Integer perPage,
            @RequestParam(required = false) String sort,
            @RequestParam(name = "sort_by", required = false) String sortBy,
            @RequestParam(name = "filter_by", required = false) String filterBy,
            @RequestParam(required = false) String filter) {
        return ResponseEntity.ok(catalogInventoryService.getAllListings(
                principal, page, perPage, sort, sortBy, filterBy, filter));
    }

    @Override
    public ResponseEntity<MessageResponse> linkListing(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody LinkListingRequest request) {
        return ResponseEntity.ok(catalogInventoryService.linkListing(principal, request));
    }

    @Override
    public ResponseEntity<FileImportIdResponse> importListings(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        return ResponseEntity.ok(catalogInventoryService.importListings(principal, file));
    }

    @Override
    public ResponseEntity<DownloadUrlResponse> exportMapped(
            @AuthenticationPrincipal AuthUserPrincipal principal) {
        return ResponseEntity.ok(catalogInventoryService.exportMappedListings(principal));
    }

    @Override
    public ResponseEntity<DownloadUrlResponse> exportUnmapped(
            @AuthenticationPrincipal AuthUserPrincipal principal) {
        return ResponseEntity.ok(catalogInventoryService.exportUnmappedListings(principal));
    }

    @Override
    public ResponseEntity<DownloadUrlResponse> exportListingSample() {
        return ResponseEntity.ok(catalogInventoryService.exportListingSample());
    }

    @Override
    public ResponseEntity<InventoryListResponse> getInventory(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestParam(required = false) Integer page,
            @RequestParam(name = "per_page", required = false) Integer perPage,
            @RequestParam(required = false) String sort,
            @RequestParam(name = "sort_by", required = false) String sortBy) {
        return ResponseEntity.ok(catalogInventoryService.getInventory(principal, page, perPage, sort, sortBy));
    }

    @Override
    public ResponseEntity<UpdateInventoryResponse> updateInventory(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @PathVariable("product_id") Long productId,
            @RequestBody UpdateInventoryRequest request) {
        return ResponseEntity.ok(catalogInventoryService.updateInventory(principal, productId, request));
    }
}
