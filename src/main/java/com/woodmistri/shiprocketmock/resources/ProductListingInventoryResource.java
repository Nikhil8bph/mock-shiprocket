package com.woodmistri.shiprocketmock.resources;

import com.woodmistri.shiprocketmock.dtos.request.CreateProductRequest;
import com.woodmistri.shiprocketmock.dtos.request.LinkListingRequest;
import com.woodmistri.shiprocketmock.dtos.request.QcProductUpdateRequest;
import com.woodmistri.shiprocketmock.dtos.request.UpdateInventoryRequest;
import com.woodmistri.shiprocketmock.dtos.response.*;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "Products, Listings & Inventory", description = "Master catalog products, channel listings, and warehouse inventory")
public interface ProductListingInventoryResource {

    @Operation(summary = "Get All Products")
    @GetMapping("/v1/external/products")
    ResponseEntity<ProductListResponse> getAllProducts(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestParam(required = false) Integer page,
            @RequestParam(name = "per_page", required = false) Integer perPage,
            @RequestParam(required = false) String sort,
            @RequestParam(name = "sort_by", required = false) String sortBy,
            @RequestParam(name = "filter_by", required = false) String filterBy,
            @RequestParam(required = false) String filter);

    @Operation(summary = "Get Specific Product Details")
    @GetMapping("/v1/external/products/show/{product_id}")
    ResponseEntity<ProductDetailResponse> getProductDetails(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @PathVariable("product_id") Long productId);

    @Operation(summary = "Add New Products")
    @PostMapping("/v1/external/products")
    ResponseEntity<ProductDetailResponse> addProduct(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody CreateProductRequest request);

    @Operation(summary = "Convert to QC Product")
    @PostMapping("/v1/external/products/qc-product-update/{productID}")
    ResponseEntity<MessageResponse> convertToQcProduct(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @PathVariable("productID") Long productId,
            @RequestBody QcProductUpdateRequest request);

    @Operation(summary = "Bulk Import Products")
    @PostMapping(value = "/v1/external/products/import", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE, MediaType.ALL_VALUE})
    ResponseEntity<FileImportIdResponse> bulkImportProducts(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestPart(value = "file", required = false) MultipartFile file);

    @Operation(summary = "Get Sample .csv Format")
    @GetMapping(value = "/v1/external/products/sample", produces = "text/csv")
    ResponseEntity<String> getSampleCsv();

    @Operation(summary = "Get All Listings")
    @GetMapping("/v1/external/listings")
    ResponseEntity<ListingListResponse> getAllListings(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestParam(required = false) Integer page,
            @RequestParam(name = "per_page", required = false) Integer perPage,
            @RequestParam(required = false) String sort,
            @RequestParam(name = "sort_by", required = false) String sortBy,
            @RequestParam(name = "filter_by", required = false) String filterBy,
            @RequestParam(required = false) String filter);

    @Operation(summary = "Map Channel Product")
    @PostMapping("/v1/external/listings/link")
    ResponseEntity<MessageResponse> linkListing(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestBody LinkListingRequest request);

    @Operation(summary = "Import Catalog Mappings")
    @PostMapping(value = "/v1/external/listings/import", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE, MediaType.ALL_VALUE})
    ResponseEntity<FileImportIdResponse> importListings(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestPart(value = "file", required = false) MultipartFile file);

    @Operation(summary = "Export Mapped Products")
    @GetMapping("/v1/external/listings/export/mapped")
    ResponseEntity<DownloadUrlResponse> exportMapped(
            @AuthenticationPrincipal AuthUserPrincipal principal);

    @Operation(summary = "Export Unmapped Products")
    @GetMapping("/v1/external/listings/export/unmapped")
    ResponseEntity<DownloadUrlResponse> exportUnmapped(
            @AuthenticationPrincipal AuthUserPrincipal principal);

    @Operation(summary = "Export Catalog Sample")
    @GetMapping("/v1/external/listings/sample")
    ResponseEntity<DownloadUrlResponse> exportListingSample();

    @Operation(summary = "Get Inventory Details")
    @GetMapping("/v1/external/inventory")
    ResponseEntity<InventoryListResponse> getInventory(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @RequestParam(required = false) Integer page,
            @RequestParam(name = "per_page", required = false) Integer perPage,
            @RequestParam(required = false) String sort,
            @RequestParam(name = "sort_by", required = false) String sortBy);

    @Operation(summary = "Update Your Inventory")
    @PutMapping("/v1/external/inventory/{product_id}/update")
    ResponseEntity<UpdateInventoryResponse> updateInventory(
            @AuthenticationPrincipal AuthUserPrincipal principal,
            @PathVariable("product_id") Long productId,
            @RequestBody UpdateInventoryRequest request);
}
