package com.woodmistri.shiprocketmock.service;

import com.woodmistri.shiprocketmock.config.SandboxProperties;
import com.woodmistri.shiprocketmock.dtos.common.FileImportDto;
import com.woodmistri.shiprocketmock.dtos.common.ListingDto;
import com.woodmistri.shiprocketmock.dtos.common.ProductDto;
import com.woodmistri.shiprocketmock.dtos.request.CreateProductRequest;
import com.woodmistri.shiprocketmock.dtos.request.LinkListingRequest;
import com.woodmistri.shiprocketmock.dtos.request.QcProductUpdateRequest;
import com.woodmistri.shiprocketmock.dtos.request.UpdateInventoryRequest;
import com.woodmistri.shiprocketmock.dtos.response.*;
import com.woodmistri.shiprocketmock.exception.ResourceNotFoundException;
import com.woodmistri.shiprocketmock.exception.ValidationApiException;
import com.woodmistri.shiprocketmock.facade.FileImportFacade;
import com.woodmistri.shiprocketmock.facade.ListingFacade;
import com.woodmistri.shiprocketmock.facade.ProductFacade;
import com.woodmistri.shiprocketmock.mapper.ApiMapper;
import com.woodmistri.shiprocketmock.security.AuthUserPrincipal;
import com.woodmistri.shiprocketmock.util.SandboxUtils;
import com.woodmistri.shiprocketmock.validation.ShiprocketValidation;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CatalogInventoryService {

    private final ProductFacade productFacade;
    private final ListingFacade listingFacade;
    private final FileImportFacade fileImportFacade;
    private final ApiMapper apiMapper;
    private final SandboxProperties sandboxProperties;

    @Transactional(readOnly = true)
    public ProductListResponse getAllProducts(
            AuthUserPrincipal principal,
            Integer page,
            Integer perPage,
            String sort,
            String sortBy,
            String filterBy,
            String filter) {
        int pageNum = page != null && page >= 1 ? page : 1;
        int size = perPage != null && perPage >= 1 ? Math.min(perPage, 100) : 15;
        Sort.Direction direction = "ASC".equalsIgnoreCase(sort) ? Sort.Direction.ASC : Sort.Direction.DESC;
        String sortField = "sku".equalsIgnoreCase(sortBy) ? "sku" : "id";
        Page<ProductDto> result = productFacade.searchProducts(
                principal.getCompanyId(), filterBy, filter,
                PageRequest.of(pageNum - 1, size, Sort.by(direction, sortField)));

        return ProductListResponse.builder()
                .data(result.getContent().stream().map(apiMapper::toProductItem).toList())
                .meta(OrderService.buildPagination(result, pageNum, size))
                .build();
    }

    @Transactional(readOnly = true)
    public ProductDetailResponse getProductDetails(AuthUserPrincipal principal, Long productId) {
        ProductDto product = productFacade.findByCompanyIdAndId(principal.getCompanyId(), productId)
                .filter(p -> !"INACTIVE".equalsIgnoreCase(p.getStatus()))
                .orElseThrow(() -> new com.woodmistri.shiprocketmock.exception.ShiprocketApiException(
                        org.springframework.http.HttpStatus.BAD_REQUEST,
                        "This product is either inactive or does not exist"));
        return ProductDetailResponse.builder()
                .data(apiMapper.toProductDetail(product))
                .build();
    }

    @Transactional
    public ProductDetailResponse addProduct(AuthUserPrincipal principal, CreateProductRequest req) {
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        ShiprocketValidation.requireNonBlank(req != null ? req.getSku() : null, "sku", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getName() : null, "name", errors);
        ShiprocketValidation.throwIfAny(errors);

        if (productFacade.existsBySku(req.getSku().trim())) {
            throw new ValidationApiException("SKU already exists",
                    Map.of("sku", List.of("A product with sku '" + req.getSku() + "' already exists.")));
        }

        ProductDto dto = apiMapper.toProductDto(req);
        dto.setCompanyId(principal.getCompanyId());
        ProductDto saved = productFacade.save(dto);

        return ProductDetailResponse.builder()
                .data(apiMapper.toProductDetail(saved))
                .build();
    }

    @Transactional
    public MessageResponse convertToQcProduct(AuthUserPrincipal principal, Long productId, QcProductUpdateRequest req) {
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        ShiprocketValidation.requireNonBlank(req != null ? req.getSku() : null, "sku", errors);
        ShiprocketValidation.requireNonBlank(req != null ? req.getProductImage() : null, "product_image", errors);
        ShiprocketValidation.throwIfAny(errors);

        ProductDto product = productFacade.findByCompanyIdAndId(principal.getCompanyId(), productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));

        product.setQcEnabled(true);
        product.setQcProductImage(req.getProductImage().trim());
        product.setQcBrandBox(SandboxUtils.safeString(req.getBrandBox()));
        product.setQcSerialNo(SandboxUtils.safeString(req.getSerialNo()));
        product.setQcSize(SandboxUtils.safeString(req.getSize()));
        product.setQcColor(SandboxUtils.safeString(req.getColor()));
        product.setQcBrand(SandboxUtils.safeString(req.getBrand()));
        product.setQcImei(SandboxUtils.safeString(req.getProductImei()));
        if (req.getCheckDamagedProduct() != null) {
            product.setQcCheckDamaged(SandboxUtils.parseFlexibleBoolean(req.getCheckDamagedProduct(), false));
        }
        productFacade.save(product);

        return MessageResponse.builder()
                .status(200)
                .message("Product details updated successfully!")
                .build();
    }

    @Transactional
    public FileImportIdResponse bulkImportProducts(AuthUserPrincipal principal, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ValidationApiException("Oops! Something went wrong.",
                    Map.of("file", List.of("The file field is required.")));
        }
        Long companyId = principal.getCompanyId();
        int imported = 0;
        String fileName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "products.csv";

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            boolean headerSkipped = false;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                if (!headerSkipped) {
                    headerSkipped = true;
                    continue;
                }
                String[] cols = line.split(",");
                if (cols.length >= 2) {
                    String sku = cols[0].trim();
                    String name = cols[1].trim();
                    if (!sku.isBlank() && !name.isBlank() && !productFacade.existsBySku(sku)) {
                        ProductDto p = new ProductDto();
                        p.setCompanyId(companyId);
                        p.setSku(sku);
                        p.setName(name);
                        p.setCategoryCode("default");
                        p.setCategoryName("Default Category");
                        p.setType("Single");
                        int qty = cols.length > 2 ? Math.max(0, SandboxUtils.parseFlexibleInt(cols[2], 10)) : 10;
                        p.setTotalQuantity(qty);
                        p.setAvailableQuantity(qty);
                        p.setMrp(cols.length > 3 ? SandboxUtils.parseFlexibleDecimal(cols[3], new BigDecimal("100.00")) : new BigDecimal("100.00"));
                        p.setCostPrice(new BigDecimal("50.00"));
                        p.setWeight(0.5);
                        p.setLengthCm(10.0);
                        p.setWidthCm(10.0);
                        p.setHeightCm(10.0);
                        p.setTaxCode("default");
                        p.setStatus("ACTIVE");
                        productFacade.save(p);
                        imported++;
                    }
                }
            }
        } catch (Exception ignored) {
        }

        FileImportDto dto = new FileImportDto();
        dto.setCompanyId(companyId);
        dto.setImportType("PRODUCT_IMPORT");
        dto.setFileName(fileName);
        dto.setStatus("COMPLETED");
        dto.setRecordsTotal(imported);
        dto.setRecordsProcessed(imported);
        dto.setRecordsFailed(0);
        dto.setMessage("Bulk product import processed successfully (" + imported + " product(s)).");
        FileImportDto saved = fileImportFacade.save(dto);

        return FileImportIdResponse.builder().id(saved.getId()).build();
    }

    public String getProductSampleCsv() {
        return "*SKU Code,*Product Name,*MRP,*Type (Single / Combo),*Category,Cost Price,Weight (Kg),Length (cm),Width (cm),Height (cm),HSN\n"
                + "SKU-SAMPLE-01,Sample Cotton Shirt,999,Single,Apparel,450,0.4,25,20,5,6109\n"
                + "SKU-SAMPLE-02,Sample Ceramic Mug,349,Single,Home,150,0.3,12,10,10,6912\n";
    }

    @Transactional(readOnly = true)
    public ListingListResponse getAllListings(
            AuthUserPrincipal principal,
            Integer page,
            Integer perPage,
            String sort,
            String sortBy,
            String filterBy,
            String filter) {
        int pageNum = page != null && page >= 1 ? page : 1;
        int size = perPage != null && perPage >= 1 ? Math.min(perPage, 100) : 15;
        Sort.Direction direction = "ASC".equalsIgnoreCase(sort) ? Sort.Direction.ASC : Sort.Direction.DESC;
        String sortField = "sku".equalsIgnoreCase(sortBy) ? "sku" : "id";
        Page<ListingDto> result = listingFacade.searchListings(
                principal.getCompanyId(), filterBy, filter,
                PageRequest.of(pageNum - 1, size, Sort.by(direction, sortField)));

        List<ListingListResponse.ListingItem> items = result.getContent().stream()
                .map(l -> ListingListResponse.ListingItem.builder()
                        .id(l.getId())
                        .title(l.getTitle())
                        .image(SandboxUtils.nonNullOrEmpty(l.getImageUrl()))
                        .price(l.getPrice().toPlainString())
                        .quantity(l.getQuantity())
                        .sku(l.getSku())
                        .channelSku(l.getChannelSku())
                        .channelId(l.getChannelId())
                        .channelName(l.getChannelName())
                        .baseChannelCode(l.getBaseChannelCode())
                        .channelProductId(l.getChannelProductId())
                        .inventory(l.getInventory())
                        .syncedOn(SandboxUtils.formatDisplay(l.getUpdatedAt()))
                        .categoryName(SandboxUtils.nonNullOrEmpty(l.getCategoryName()))
                        .product(ListingListResponse.ListingProduct.builder()
                                .weight("0.5")
                                .dimensions(ListingListResponse.Dimensions.builder()
                                        .length("10").width("10").height("10").build())
                                .build())
                        .build())
                .toList();

        return ListingListResponse.builder()
                .data(items)
                .meta(OrderService.buildPagination(result, pageNum, size))
                .build();
    }

    @Transactional
    public MessageResponse linkListing(AuthUserPrincipal principal, LinkListingRequest req) {
        Long companyId = principal.getCompanyId();
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        Long productId = SandboxUtils.parseFlexibleLong(req != null ? req.getProductId() : null, null);
        Long listingId = SandboxUtils.parseFlexibleLong(req != null ? req.getListingId() : null, null);
        ShiprocketValidation.requireNonNull(productId, "product_id", errors);
        ShiprocketValidation.requireNonNull(listingId, "listing_id", errors);
        ShiprocketValidation.throwIfAny(errors);

        ProductDto product = productFacade.findByCompanyIdAndId(companyId, productId)
                .orElseThrow(() -> new com.woodmistri.shiprocketmock.exception.ShiprocketApiException(
                        org.springframework.http.HttpStatus.BAD_REQUEST, "Product ID not found"));
        ListingDto listing = listingFacade.findByCompanyIdAndId(companyId, listingId)
                .orElseThrow(() -> new com.woodmistri.shiprocketmock.exception.ShiprocketApiException(
                        org.springframework.http.HttpStatus.BAD_REQUEST, "Listing ID not found"));

        if (listing.isMapped()) {
            throw new com.woodmistri.shiprocketmock.exception.ShiprocketApiException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "Listing already mapped");
        }

        listing.setProductId(product.getId());
        listing.setSku(product.getSku());
        listing.setMapped(true);
        listingFacade.save(listing);

        return MessageResponse.builder()
                .statusCode(200)
                .message("Linking success")
                .build();
    }

    @Transactional
    public FileImportIdResponse importListings(AuthUserPrincipal principal, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new com.woodmistri.shiprocketmock.exception.ShiprocketApiException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "File required");
        }
        String fileName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "listings.csv";
        FileImportDto dto = new FileImportDto();
        dto.setCompanyId(principal.getCompanyId());
        dto.setImportType("LISTING_IMPORT");
        dto.setFileName(fileName);
        dto.setStatus("COMPLETED");
        dto.setRecordsTotal(1);
        dto.setRecordsProcessed(1);
        dto.setRecordsFailed(0);
        dto.setMessage("Catalog mappings import processed successfully.");
        FileImportDto saved = fileImportFacade.save(dto);
        return FileImportIdResponse.builder().id(saved.getId()).build();
    }

    public DownloadUrlResponse exportMappedListings(AuthUserPrincipal principal) {
        return DownloadUrlResponse.builder()
                .downloadUrl(sandboxProperties.getBaseUrl() + "/v1/external/sandbox/documents/listings-mapped/" + principal.getCompanyId())
                .build();
    }

    public DownloadUrlResponse exportUnmappedListings(AuthUserPrincipal principal) {
        return DownloadUrlResponse.builder()
                .downloadUrl(sandboxProperties.getBaseUrl() + "/v1/external/sandbox/documents/listings-unmapped/" + principal.getCompanyId())
                .build();
    }

    public DownloadUrlResponse exportListingSample() {
        return DownloadUrlResponse.builder()
                .downloadUrl(sandboxProperties.getBaseUrl() + "/v1/external/sandbox/documents/listings-sample/0")
                .build();
    }

    @Transactional(readOnly = true)
    public InventoryListResponse getInventory(
            AuthUserPrincipal principal,
            Integer page,
            Integer perPage,
            String sort,
            String sortBy) {
        int pageNum = page != null && page >= 1 ? page : 1;
        int size = perPage != null && perPage >= 1 ? Math.min(perPage, 100) : 15;
        Sort.Direction direction = "ASC".equalsIgnoreCase(sort) ? Sort.Direction.ASC : Sort.Direction.DESC;
        String sortField = "sku".equalsIgnoreCase(sortBy) ? "sku" : "id";

        Page<ProductDto> result = productFacade.searchProducts(
                principal.getCompanyId(), null, null,
                PageRequest.of(pageNum - 1, size, Sort.by(direction, sortField)));

        return InventoryListResponse.builder()
                .data(result.getContent().stream().map(apiMapper::toInventoryItem).toList())
                .meta(OrderService.buildPagination(result, pageNum, size))
                .build();
    }

    @Transactional
    public UpdateInventoryResponse updateInventory(
            AuthUserPrincipal principal, Long productId, UpdateInventoryRequest req) {
        Map<String, List<String>> errors = ShiprocketValidation.newErrors();
        Integer qty = SandboxUtils.parseFlexibleInt(req != null ? req.getQuantity() : null, null);
        String action = req != null ? SandboxUtils.safeString(req.getAction()) : null;
        ShiprocketValidation.requireNonNull(qty, "quantity", errors);
        ShiprocketValidation.requireNonBlank(action, "action", errors);
        ShiprocketValidation.throwIfAny(errors);

        ProductDto product = productFacade.findByCompanyIdAndId(principal.getCompanyId(), productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));
        if (product.getIsCombo() == 1 || "Combo".equalsIgnoreCase(product.getType())) {
            throw new com.woodmistri.shiprocketmock.exception.ShiprocketApiException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "Cannot update inventory for a combo product");
        }

        String act = action.toLowerCase();
        int available = product.getAvailableQuantity();
        int blocked = product.getBlockedQuantity();
        if ("add".equals(act)) {
            available += Math.max(0, qty);
        } else if ("remove".equals(act)) {
            available = Math.max(0, available - Math.max(0, qty));
        } else if ("replace".equals(act)) {
            available = Math.max(0, qty);
        } else {
            throw new ValidationApiException("Invalid inventory action",
                    Map.of("action", List.of("Action must be 'add', 'replace', or 'remove'.")));
        }

        product.setAvailableQuantity(available);
        product.setTotalQuantity(available + blocked);
        ProductDto saved = productFacade.save(product);

        return UpdateInventoryResponse.builder()
                .data(UpdateInventoryResponse.InventoryData.builder()
                        .availableQuantity(saved.getAvailableQuantity())
                        .blockedQuantity(saved.getBlockedQuantity())
                        .totalQuantity(saved.getTotalQuantity())
                        .build())
                .build();
    }
}
