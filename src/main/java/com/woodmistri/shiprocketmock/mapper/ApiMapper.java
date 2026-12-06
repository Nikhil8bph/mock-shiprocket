package com.woodmistri.shiprocketmock.mapper;

import com.woodmistri.shiprocketmock.dtos.common.*;
import com.woodmistri.shiprocketmock.dtos.request.*;
import com.woodmistri.shiprocketmock.dtos.response.*;
import com.woodmistri.shiprocketmock.util.SandboxUtils;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ApiMapper {

    // ===== Request -> DTO =====

    default OrderItemDto toOrderItemDto(OrderItemRequest req) {
        if (req == null) {
            return null;
        }
        OrderItemDto dto = new OrderItemDto();
        dto.setName(req.getName() != null ? req.getName().trim() : "Item");
        dto.setSku(req.getSku() != null ? req.getSku().trim() : "SKU-" + System.currentTimeMillis());
        dto.setChannelSku(dto.getSku());
        dto.setUnits(Math.max(1, SandboxUtils.parseFlexibleInt(req.getUnits(), 1)));
        dto.setSellingPrice(SandboxUtils.parseFlexibleDecimal(req.getSellingPrice(), BigDecimal.ZERO));
        dto.setDiscount(SandboxUtils.parseFlexibleDecimal(req.getDiscount(), BigDecimal.ZERO));
        dto.setTax(SandboxUtils.parseFlexibleDecimal(req.getTax(), BigDecimal.ZERO));
        dto.setHsn(SandboxUtils.safeString(req.getHsn()));
        dto.setBrand(SandboxUtils.safeString(req.getBrand()));
        dto.setColor(SandboxUtils.safeString(req.getColor()));
        dto.setSize(SandboxUtils.safeString(req.getSize()));
        dto.setQcEnable(SandboxUtils.parseFlexibleBoolean(req.getQcEnable(), false));
        dto.setQcProductName(SandboxUtils.safeString(req.getQcProductName()));
        dto.setQcProductImage(SandboxUtils.safeString(req.getQcProductImage()));
        dto.setQcBrand(SandboxUtils.safeString(req.getQcBrand()));
        dto.setQcColor(SandboxUtils.safeString(req.getQcColor()));
        dto.setQcSize(SandboxUtils.safeString(req.getQcSize()));
        dto.setQcSerialNo(SandboxUtils.safeString(req.getQcSerialNo()));
        dto.setQcUsedCheck(SandboxUtils.safeString(req.getQcUsedCheck()));
        dto.setQcSealtagCheck(SandboxUtils.safeString(req.getQcSealtagCheck()));
        dto.setQcBrandBox(SandboxUtils.safeString(req.getQcBrandBox()));
        dto.setQcCheckDamagedProduct(SandboxUtils.safeString(req.getQcCheckDamagedProduct()));
        dto.setStatus("NEW");
        dto.setMapped(true);
        return dto;
    }

    default OrderDto toOrderDto(CreateOrderRequest req) {
        if (req == null) {
            return null;
        }
        OrderDto dto = new OrderDto();
        dto.setChannelOrderId(SandboxUtils.safeString(req.getOrderId()));
        dto.setOrderDate(req.getOrderDate() != null && !req.getOrderDate().isBlank()
                ? req.getOrderDate().trim()
                : SandboxUtils.formatSqlNow());
        dto.setPickupLocation(SandboxUtils.safeString(req.getPickupLocation()));
        dto.setPickupLocationId(SandboxUtils.parseFlexibleLong(req.getPickupLocationId(), null));
        dto.setChannelId(SandboxUtils.parseFlexibleLong(req.getChannelId(), null));
        dto.setComment(SandboxUtils.safeString(req.getComment()));
        dto.setResellerName(SandboxUtils.safeString(req.getResellerName()));
        dto.setCompanyName(SandboxUtils.safeString(req.getCompanyName()));
        dto.setBillingCustomerName(SandboxUtils.safeString(req.getBillingCustomerName()));
        dto.setBillingLastName(SandboxUtils.safeString(req.getBillingLastName()));
        dto.setBillingAddress(SandboxUtils.safeString(req.getBillingAddress()));
        dto.setBillingAddress2(SandboxUtils.safeString(req.getBillingAddress2()));
        dto.setBillingIsdCode(SandboxUtils.safeString(req.getBillingIsdCode()));
        dto.setBillingCity(SandboxUtils.safeString(req.getBillingCity()));
        dto.setBillingPincode(SandboxUtils.safeString(req.getBillingPincode()));
        dto.setBillingState(SandboxUtils.safeString(req.getBillingState()));
        dto.setBillingCountry(SandboxUtils.safeString(req.getBillingCountry()));
        dto.setBillingEmail(SandboxUtils.safeString(req.getBillingEmail()));
        dto.setBillingPhone(SandboxUtils.safeString(req.getBillingPhone()));
        dto.setBillingAlternatePhone(SandboxUtils.safeString(req.getBillingAlternatePhone()));

        boolean same = SandboxUtils.parseFlexibleBoolean(req.getShippingIsBilling(), true);
        dto.setShippingIsBilling(same);
        if (same) {
            dto.setShippingCustomerName(dto.getBillingCustomerName());
            dto.setShippingLastName(dto.getBillingLastName());
            dto.setShippingAddress(dto.getBillingAddress());
            dto.setShippingAddress2(dto.getBillingAddress2());
            dto.setShippingIsdCode(dto.getBillingIsdCode());
            dto.setShippingCity(dto.getBillingCity());
            dto.setShippingPincode(dto.getBillingPincode());
            dto.setShippingState(dto.getBillingState());
            dto.setShippingCountry(dto.getBillingCountry());
            dto.setShippingEmail(dto.getBillingEmail());
            dto.setShippingPhone(dto.getBillingPhone());
        } else {
            dto.setShippingCustomerName(SandboxUtils.safeString(req.getShippingCustomerName()));
            dto.setShippingLastName(SandboxUtils.safeString(req.getShippingLastName()));
            dto.setShippingAddress(SandboxUtils.safeString(req.getShippingAddress()));
            dto.setShippingAddress2(SandboxUtils.safeString(req.getShippingAddress2()));
            dto.setShippingIsdCode(SandboxUtils.safeString(req.getIsdCode()));
            dto.setShippingCity(SandboxUtils.safeString(req.getShippingCity()));
            dto.setShippingPincode(SandboxUtils.safeString(req.getShippingPincode()));
            dto.setShippingCountry(SandboxUtils.safeString(req.getShippingCountry()));
            dto.setShippingState(SandboxUtils.safeString(req.getShippingState()));
            dto.setShippingEmail(SandboxUtils.safeString(req.getShippingEmail()));
            dto.setShippingPhone(SandboxUtils.safeString(req.getShippingPhone()));
        }

        dto.setPaymentMethod(req.getPaymentMethod() != null ? req.getPaymentMethod().trim() : "Prepaid");
        dto.setShippingCharges(SandboxUtils.parseFlexibleDecimal(req.getShippingCharges(), BigDecimal.ZERO));
        dto.setGiftwrapCharges(SandboxUtils.parseFlexibleDecimal(req.getGiftwrapCharges(), BigDecimal.ZERO));
        dto.setTransactionCharges(SandboxUtils.parseFlexibleDecimal(req.getTransactionCharges(), BigDecimal.ZERO));
        dto.setTotalDiscount(SandboxUtils.parseFlexibleDecimal(req.getTotalDiscount(), BigDecimal.ZERO));
        BigDecimal subTotal = SandboxUtils.parseFlexibleDecimal(req.getSubTotal(), BigDecimal.ZERO);
        dto.setSubTotal(subTotal);
        dto.setTotal(subTotal.add(dto.getShippingCharges()).add(dto.getGiftwrapCharges()).add(dto.getTransactionCharges()));
        dto.setLengthCm(Math.max(0.5, SandboxUtils.parseFlexibleDouble(req.getLength(), 10.0)));
        dto.setBreadthCm(Math.max(0.5, SandboxUtils.parseFlexibleDouble(req.getBreadth(), 10.0)));
        dto.setHeightCm(Math.max(0.5, SandboxUtils.parseFlexibleDouble(req.getHeight(), 10.0)));
        dto.setWeightKg(Math.max(0.05, SandboxUtils.parseFlexibleDouble(req.getWeight(), 0.5)));
        dto.setEwaybillNo(SandboxUtils.safeString(req.getEwaybillNo()));
        dto.setCustomerGstin(SandboxUtils.safeString(req.getCustomerGstin()));
        dto.setInvoiceNumber(SandboxUtils.safeString(req.getInvoiceNumber()));
        dto.setOrderType(SandboxUtils.safeString(req.getOrderType()));
        dto.setIsDocument(SandboxUtils.parseFlexibleInt(req.getIsDocument(), 0));
        dto.setCurrency(req.getCurrency() != null && !req.getCurrency().isBlank() ? req.getCurrency().trim() : "INR");

        if (req.getOrderItems() != null) {
            BigDecimal taxSum = BigDecimal.ZERO;
            for (OrderItemRequest itemReq : req.getOrderItems()) {
                OrderItemDto itemDto = toOrderItemDto(itemReq);
                if (itemDto != null) {
                    dto.getItems().add(itemDto);
                    taxSum = taxSum.add(itemDto.getTax());
                }
            }
            dto.setTax(taxSum);
        }
        return dto;
    }

    default PickupLocationDto toPickupLocationDto(AddPickupLocationRequest req) {
        if (req == null) {
            return null;
        }
        PickupLocationDto dto = new PickupLocationDto();
        dto.setPickupLocation(req.getPickupLocation().trim());
        dto.setPickupCode(req.getPickupLocation().trim().toUpperCase().replaceAll("[^A-Z0-9]", "_"));
        dto.setName(req.getName().trim());
        dto.setEmail(req.getEmail().trim());
        dto.setPhone(SandboxUtils.safeString(req.getPhone()));
        dto.setAlternatePhone(SandboxUtils.safeString(req.getAlternatePhone()));
        dto.setAddress(req.getAddress().trim());
        dto.setAddress2(SandboxUtils.safeString(req.getAddress2()));
        dto.setCity(req.getCity().trim());
        dto.setState(req.getState().trim());
        dto.setCountry(req.getCountry().trim());
        dto.setPinCode(SandboxUtils.safeString(req.getPinCode()));
        dto.setLat(SandboxUtils.safeString(req.getLat()));
        dto.setLng(SandboxUtils.safeString(req.getLng()));
        dto.setGstin(SandboxUtils.safeString(req.getGstin()));
        dto.setAddressType(SandboxUtils.safeString(req.getAddressType()));
        dto.setVendorName(SandboxUtils.safeString(req.getVendorName()));
        dto.setStatus(1);
        dto.setPhoneVerified(1);
        dto.setIsPrimaryLocation(0);
        return dto;
    }

    default ProductDto toProductDto(CreateProductRequest req) {
        if (req == null) {
            return null;
        }
        ProductDto dto = new ProductDto();
        dto.setName(req.getName().trim());
        dto.setSku(req.getSku().trim());
        dto.setCategoryCode(req.getCategoryCode() != null && !req.getCategoryCode().isBlank() ? req.getCategoryCode().trim() : "default");
        dto.setCategoryName(req.getCategoryName() != null && !req.getCategoryName().isBlank() ? req.getCategoryName().trim() : "Default Category");
        dto.setType(req.getType() != null && !req.getType().isBlank() ? req.getType().trim() : "Single");
        int qty = Math.max(0, SandboxUtils.parseFlexibleInt(req.getQty(), 0));
        dto.setTotalQuantity(qty);
        dto.setAvailableQuantity(qty);
        dto.setBlockedQuantity(0);
        dto.setHsn(SandboxUtils.safeString(req.getHsn()));
        dto.setDescription(SandboxUtils.safeString(req.getDescription()));
        dto.setWeight(SandboxUtils.parseFlexibleDouble(req.getWeight(), 0.5));
        dto.setLengthCm(SandboxUtils.parseFlexibleDouble(req.getLength(), 10.0));
        dto.setWidthCm(SandboxUtils.parseFlexibleDouble(req.getWidth(), 10.0));
        dto.setHeightCm(SandboxUtils.parseFlexibleDouble(req.getHeight(), 10.0));
        dto.setSize(SandboxUtils.safeString(req.getSize()));
        dto.setCostPrice(SandboxUtils.parseFlexibleDecimal(req.getCostPrice(), BigDecimal.ZERO));
        dto.setMrp(SandboxUtils.parseFlexibleDecimal(req.getMrp(), BigDecimal.ZERO));
        dto.setTaxCode(req.getTaxCode() != null && !req.getTaxCode().isBlank() ? req.getTaxCode().trim() : "default");
        dto.setLowStock(Math.max(0, SandboxUtils.parseFlexibleInt(req.getLowStock(), 0)));
        dto.setEan(SandboxUtils.safeString(req.getEan()));
        dto.setUpc(SandboxUtils.safeString(req.getUpc()));
        dto.setIsbn(SandboxUtils.safeString(req.getIsbn()));
        dto.setColor(SandboxUtils.safeString(req.getColor()));
        dto.setBrand(SandboxUtils.safeString(req.getBrand()));
        dto.setImeiSerialnumber(SandboxUtils.safeString(req.getImeiSerialnumber()));
        dto.setImageUrl(SandboxUtils.safeString(req.getImageUrl()));
        boolean active = req.getStatus() == null || SandboxUtils.parseFlexibleBoolean(req.getStatus(), true);
        dto.setStatus(active ? "ACTIVE" : "INACTIVE");
        if (req.getQcDetails() != null) {
            dto.setQcEnabled(true);
            dto.setQcProductImage(SandboxUtils.safeString(req.getQcDetails().getProductImage()));
            dto.setQcBrand(SandboxUtils.safeString(req.getQcDetails().getBrand()));
            dto.setQcColor(SandboxUtils.safeString(req.getQcDetails().getColor()));
            dto.setQcSize(SandboxUtils.safeString(req.getQcDetails().getSize()));
            dto.setQcImei(SandboxUtils.safeString(req.getQcDetails().getProductImei()));
            dto.setQcSerialNo(SandboxUtils.safeString(req.getQcDetails().getSerialNo()));
            dto.setQcCheckDamaged(SandboxUtils.parseFlexibleBoolean(req.getQcDetails().getCheckDamagedProduct(), false));
        }
        return dto;
    }

    @Mapping(target = "companyId", ignore = true)
    @Mapping(target = "id", ignore = true)
    ChannelDto toChannelDto(CreateChannelRequest req);

    BankDetailDto toBankDetailDto(AddBankDetailsRequest req);

    // ===== DTO -> Response =====

    default LoginResponse toLoginResponse(ApiUserDto user, String token) {
        return LoginResponse.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .companyId(user.getCompanyId())
                .createdAt(SandboxUtils.formatSql(user.getCreatedAt()))
                .token(token)
                .build();
    }

    default OrderListResponse.OrderSummary toOrderSummary(OrderDto order) {
        List<OrderListResponse.OrderProductSummary> products = order.getItems().stream()
                .map(i -> OrderListResponse.OrderProductSummary.builder()
                        .id(i.getId())
                        .channelOrderProductId(i.getChannelOrderProductId() != null ? i.getChannelOrderProductId() : String.valueOf(i.getId()))
                        .name(i.getName())
                        .channelSku(i.getChannelSku() != null ? i.getChannelSku() : i.getSku())
                        .sku(i.getSku())
                        .quantity(i.getUnits())
                        .productId(i.getProductId())
                        .available(i.getUnits())
                        .status(i.getStatus())
                        .hsn(SandboxUtils.nonNullOrEmpty(i.getHsn()))
                        .build())
                .toList();

        List<OrderListResponse.OrderShipmentSummary> shipments = order.getShipments().stream()
                .map(s -> OrderListResponse.OrderShipmentSummary.builder()
                        .id(s.getId())
                        .isdCode(SandboxUtils.nonNullOrEmpty(order.getShippingIsdCode()))
                        .courier(SandboxUtils.nonNullOrEmpty(s.getCourierName()))
                        .srCourierId(s.getCourierCompanyId())
                        .weight(s.getWeight())
                        .length(s.getLengthCm())
                        .breadth(s.getBreadthCm())
                        .height(s.getHeightCm())
                        .dimensions(s.getDimensions())
                        .pickupScheduledDate(s.getPickupScheduledDate())
                        .pickupTokenNumber(s.getPickupTokenNumber())
                        .awb(SandboxUtils.nonNullOrEmpty(s.getAwbCode()))
                        .returnAwb(SandboxUtils.nonNullOrEmpty(s.getReturnAwbCode()))
                        .volumetricWeight(s.getVolumetricWeight())
                        .pod(s.getPod())
                        .etd(s.getEtd() != null ? s.getEtd() : "NA")
                        .rtoDeliveredDate("0000-00-00 00:00:00")
                        .deliveredDate(SandboxUtils.formatSql(s.getDeliveredDate()))
                        .etdEscalationBtn(false)
                        .build())
                .toList();

        return OrderListResponse.OrderSummary.builder()
                .id(order.getId())
                .channelId(order.getChannelId())
                .channelName(order.getChannelName())
                .baseChannelCode(order.getBaseChannelCode())
                .channelOrderId(order.getChannelOrderId())
                .customerName(SandboxUtils.nonNullOrEmpty(order.getShippingCustomerName() != null ? order.getShippingCustomerName() : order.getBillingCustomerName()))
                .customerEmail(SandboxUtils.nonNullOrEmpty(order.getShippingEmail() != null ? order.getShippingEmail() : order.getBillingEmail()))
                .customerPhone(SandboxUtils.nonNullOrEmpty(order.getShippingPhone() != null ? order.getShippingPhone() : order.getBillingPhone()))
                .customerPincode(SandboxUtils.nonNullOrEmpty(order.getShippingPincode() != null ? order.getShippingPincode() : order.getBillingPincode()))
                .pickupCode(SandboxUtils.nonNullOrEmpty(order.getPickupPincode()))
                .pickupLocation(SandboxUtils.nonNullOrEmpty(order.getPickupLocation()))
                .paymentStatus("")
                .total(order.getTotal().setScale(2, RoundingMode.HALF_UP).toPlainString())
                .tax(order.getTax().setScale(2, RoundingMode.HALF_UP).toPlainString())
                .sla(order.getSla())
                .shippingMethod(order.getShippingMethod())
                .expedited(0)
                .status(order.getStatus())
                .statusCode(order.getStatusCode())
                .paymentMethod(order.getPaymentMethod().toLowerCase())
                .isInternational(order.getIsInternational())
                .purposeOfShipment(0)
                .channelCreatedAt(SandboxUtils.formatDisplay(order.getCreatedAt()))
                .createdAt(SandboxUtils.formatDisplay(order.getCreatedAt()))
                .updatedAt(SandboxUtils.formatDisplay(order.getUpdatedAt()))
                .products(products)
                .shipments(shipments)
                .build();
    }

    default OrderDetailResponse toOrderDetailResponse(OrderDto order) {
        OrderListResponse.OrderSummary summary = toOrderSummary(order);
        OrderDetailResponse.OrderDetail detail = OrderDetailResponse.OrderDetail.builder()
                .id(order.getId())
                .channelId(order.getChannelId())
                .channelName(order.getChannelName())
                .baseChannelCode(order.getBaseChannelCode())
                .isInternational(order.getIsInternational())
                .isDocument(order.getIsDocument())
                .channelOrderId(order.getChannelOrderId())
                .customerName(summary.getCustomerName())
                .customerEmail(summary.getCustomerEmail())
                .customerPhone(summary.getCustomerPhone())
                .customerAddress(order.getShippingAddress() != null ? order.getShippingAddress() : order.getBillingAddress())
                .customerAddress2(order.getShippingAddress2() != null ? order.getShippingAddress2() : order.getBillingAddress2())
                .customerCity(order.getShippingCity() != null ? order.getShippingCity() : order.getBillingCity())
                .customerState(order.getShippingState() != null ? order.getShippingState() : order.getBillingState())
                .customerPincode(summary.getCustomerPincode())
                .customerCountry(order.getShippingCountry() != null ? order.getShippingCountry() : order.getBillingCountry())
                .pickupCode(SandboxUtils.nonNullOrEmpty(order.getPickupPincode()))
                .pickupLocation(SandboxUtils.nonNullOrEmpty(order.getPickupLocation()))
                .pickupLocationId(order.getPickupLocationId() != null ? String.valueOf(order.getPickupLocationId()) : "")
                .currency(order.getCurrency())
                .paymentStatus("")
                .deliveryCode(summary.getCustomerPincode())
                .total(order.getTotal())
                .netTotal(order.getTotal().setScale(2, RoundingMode.HALF_UP).toPlainString())
                .otherCharges(order.getShippingCharges().setScale(2, RoundingMode.HALF_UP).toPlainString())
                .otherDiscounts(order.getTotalDiscount().setScale(2, RoundingMode.HALF_UP).toPlainString())
                .giftwrapCharges(order.getGiftwrapCharges().setScale(2, RoundingMode.HALF_UP).toPlainString())
                .expedited(0)
                .sla(order.getSla())
                .cod("cod".equalsIgnoreCase(order.getPaymentMethod()) ? 1 : 0)
                .tax(order.getTax())
                .discount(order.getTotalDiscount())
                .status(order.getStatus())
                .subStatus(order.getSubStatus())
                .statusCode(order.getStatusCode())
                .masterStatus(SandboxUtils.nonNullOrEmpty(order.getMasterStatus()))
                .paymentMethod(order.getPaymentMethod().toLowerCase())
                .purposeOfShipment(0)
                .channelCreatedAt(summary.getChannelCreatedAt())
                .createdAt(summary.getCreatedAt())
                .orderDate(order.getOrderDate())
                .updatedAt(summary.getUpdatedAt())
                .products(summary.getProducts())
                .shipments(summary.getShipments() != null && !summary.getShipments().isEmpty()
                        ? summary.getShipments().get(0) : null)
                .build();
        return OrderDetailResponse.builder().data(detail).build();
    }

    default CourierListResponse.CourierItem toCourierItem(CourierDto dto) {
        return CourierListResponse.CourierItem.builder()
                .isOwnKeyCourier(0)
                .ownkeyCourierId(0)
                .id(dto.getId())
                .minWeight(dto.getMinWeight())
                .baseCourierId(dto.getBaseCourierId())
                .name(dto.getName())
                .useSrPostcodes(1)
                .type(dto.getType())
                .status(dto.getStatus())
                .courierType(dto.getCourierType())
                .masterCompany(dto.getMasterCompany())
                .serviceType(dto.getServiceType())
                .mode(dto.getMode())
                .image(CourierListResponse.CourierImage.builder()
                        .logo("post_order/img/courier/" + dto.getId() + ".png")
                        .smallLogo("post_order/img/courier/thumb/" + dto.getId() + ".jpg")
                        .emailLogoS3Path(dto.getId() + ".png")
                        .build())
                .realtimeTracking(dto.getRealtimeTracking())
                .deliveryBoyContact("Not Available")
                .podAvailable(dto.getPodAvailable())
                .callBeforeDelivery(dto.getCallBeforeDelivery())
                .activatedDate(dto.getActivatedDate())
                .newestDate(null)
                .shipmentCount("")
                .isHyperlocal(dto.isHyperlocal() ? 1 : 0)
                .build();
    }

    default NdrListResponse.NdrItem toNdrItem(NdrCaseDto dto) {
        List<NdrListResponse.NdrHistoryItem> historyItems = dto.getHistory().stream()
                .map(h -> NdrListResponse.NdrHistoryItem.builder()
                        .id(h.getId())
                        .ndrId(dto.getId())
                        .ndrReason(h.getNdrReason())
                        .actionBy(h.getActionBy())
                        .ndrAttempt(h.getNdrAttempt())
                        .medium(h.getMedium())
                        .ndrPushStatus(h.getNdrPushStatus())
                        .comment(SandboxUtils.nonNullOrEmpty(h.getComment()))
                        .callCenterCallRecording("")
                        .callCenterRecordingDate("")
                        .proofRecording(h.getProofRecording())
                        .proofImage(h.getProofImage())
                        .smsResponse(h.getSmsResponse())
                        .ndrRaisedAt(h.getNdrRaisedAt())
                        .build())
                .toList();

        return NdrListResponse.NdrItem.builder()
                .id(dto.getId())
                .shipmentId(dto.getShipmentId())
                .customerName(dto.getCustomerName())
                .customerEmail(dto.getCustomerEmail())
                .customerPhone(dto.getCustomerPhone())
                .customerAddress(dto.getCustomerAddress())
                .customerAddress2(dto.getCustomerAddress2())
                .customerCity(dto.getCustomerCity())
                .customerState(dto.getCustomerState())
                .customerPincode(dto.getCustomerPincode())
                .paymentStatus(dto.getPaymentStatus())
                .status(dto.getStatus())
                .statusCode(dto.getStatusCode())
                .paymentMethod(dto.getPaymentMethod())
                .createdAt(SandboxUtils.formatDisplay(dto.getCreatedAt()))
                .reason(dto.getReason())
                .attempts(dto.getAttempts())
                .ndrRaisedAt(dto.getNdrRaisedAt())
                .courier(dto.getCourier())
                .awbCode(dto.getAwbCode())
                .escalationStatus(dto.getEscalationStatus())
                .productName(dto.getProductName())
                .productPrice(dto.getProductPrice())
                .shipmentChannelId(dto.getShipmentChannelId())
                .history(historyItems)
                .deliveredDate(SandboxUtils.nonNullOrEmpty(dto.getDeliveredDate()))
                .build();
    }

    default ProductListResponse.ProductItem toProductItem(ProductDto p) {
        return ProductListResponse.ProductItem.builder()
                .id(p.getId())
                .sku(p.getSku())
                .hsn(SandboxUtils.nonNullOrEmpty(p.getHsn()))
                .name(p.getName())
                .description(SandboxUtils.nonNullOrEmpty(p.getDescription()))
                .categoryCode(p.getCategoryCode())
                .categoryName(p.getCategoryName())
                .categoryTaxCode(SandboxUtils.nonNullOrEmpty(p.getCategoryTaxCode()))
                .image(SandboxUtils.nonNullOrEmpty(p.getImageUrl()))
                .weight(p.getWeight() + " kg")
                .size(SandboxUtils.nonNullOrEmpty(p.getSize()))
                .costPrice(p.getCostPrice().setScale(2, RoundingMode.HALF_UP).toPlainString())
                .mrp(p.getMrp().setScale(2, RoundingMode.HALF_UP).toPlainString())
                .taxCode(p.getTaxCode())
                .lowStock(p.getLowStock())
                .ean(SandboxUtils.nonNullOrEmpty(p.getEan()))
                .upc(SandboxUtils.nonNullOrEmpty(p.getUpc()))
                .isbn(SandboxUtils.nonNullOrEmpty(p.getIsbn()))
                .createdAt(SandboxUtils.formatDisplay(p.getCreatedAt()))
                .updatedAt(SandboxUtils.formatDisplay(p.getUpdatedAt()))
                .quantity(p.getAvailableQuantity())
                .color(SandboxUtils.nonNullOrEmpty(p.getColor()))
                .brand(SandboxUtils.nonNullOrEmpty(p.getBrand()))
                .dimensions(String.format("%.0f x %.0f x %.0f cm", p.getLengthCm(), p.getWidthCm(), p.getHeightCm()))
                .status(p.getStatus())
                .type(p.getType())
                .build();
    }

    default ProductDetailResponse.ProductDetail toProductDetail(ProductDto p) {
        return ProductDetailResponse.ProductDetail.builder()
                .id(p.getId())
                .sku(p.getSku())
                .name(p.getName())
                .description(SandboxUtils.nonNullOrEmpty(p.getDescription()))
                .categoryCode(p.getCategoryCode())
                .categoryName(p.getCategoryName())
                .categoryTaxCode(SandboxUtils.nonNullOrEmpty(p.getCategoryTaxCode()))
                .image(SandboxUtils.nonNullOrEmpty(p.getImageUrl()))
                .weight(String.format("%.3f", p.getWeight()))
                .size(SandboxUtils.nonNullOrEmpty(p.getSize()))
                .costPrice(p.getCostPrice().setScale(2, RoundingMode.HALF_UP).toPlainString())
                .mrp(p.getMrp().setScale(2, RoundingMode.HALF_UP).toPlainString())
                .taxCode(p.getTaxCode())
                .lowStock(p.getLowStock())
                .ean(SandboxUtils.nonNullOrEmpty(p.getEan()))
                .upc(SandboxUtils.nonNullOrEmpty(p.getUpc()))
                .isbn(SandboxUtils.nonNullOrEmpty(p.getIsbn()))
                .createdAt(SandboxUtils.formatDisplay(p.getCreatedAt()))
                .updatedAt(SandboxUtils.formatDisplay(p.getUpdatedAt()))
                .quantity(p.getAvailableQuantity())
                .color(SandboxUtils.nonNullOrEmpty(p.getColor()))
                .brand(SandboxUtils.nonNullOrEmpty(p.getBrand()))
                .dimensions(String.format("%.2f x %.2f x %.2f", p.getLengthCm(), p.getWidthCm(), p.getHeightCm()))
                .status(p.getStatus())
                .isCombo(p.getIsCombo())
                .build();
    }

    default InventoryListResponse.InventoryItem toInventoryItem(ProductDto p) {
        return InventoryListResponse.InventoryItem.builder()
                .id(p.getId())
                .sku(p.getSku())
                .categoryName(p.getCategoryName())
                .isCombo(p.getIsCombo())
                .name(p.getName())
                .type(p.getType())
                .color(SandboxUtils.nonNullOrEmpty(p.getColor()))
                .brand(SandboxUtils.nonNullOrEmpty(p.getBrand()))
                .totalQuantity(p.getTotalQuantity())
                .availableQuantity(p.getAvailableQuantity())
                .blockedQuantity(p.getBlockedQuantity())
                .updatedOn(SandboxUtils.formatDisplay(p.getUpdatedAt()))
                .build();
    }

    CountryListResponse.CountryItem toCountryItem(CountryDto dto);

    CountryZoneListResponse.ZoneItem toZoneItem(CountryZoneDto dto);

    default PostcodeDetailsResponse toPostcodeDetailsResponse(PostcodeLocalityDto dto) {
        List<String> localities = dto.getLocalitiesCsv() == null || dto.getLocalitiesCsv().isBlank()
                ? Collections.emptyList()
                : Arrays.stream(dto.getLocalitiesCsv().split(",")).map(String::trim).toList();
        return PostcodeDetailsResponse.builder()
                .success(true)
                .postcodeDetails(PostcodeDetailsResponse.PostcodeDetails.builder()
                        .postcode(dto.getPostcode())
                        .city(dto.getCity())
                        .locality(localities)
                        .state(dto.getState())
                        .stateCode(dto.getStateCode())
                        .longitude(dto.getLongitude())
                        .latitude(dto.getLatitude())
                        .build())
                .build();
    }

    default StatementListResponse.StatementItem toStatementItem(WalletStatementDto dto) {
        return StatementListResponse.StatementItem.builder()
                .transactionId(dto.getTransactionId())
                .orderId(SandboxUtils.nonNullOrEmpty(dto.getOrderId()))
                .channelOrderId(SandboxUtils.nonNullOrEmpty(dto.getChannelOrderId()))
                .awbCode(SandboxUtils.nonNullOrEmpty(dto.getAwbCode()))
                .returnAwbCode(dto.getReturnAwbCode())
                .appliedWeight(SandboxUtils.nonNullOrEmpty(dto.getAppliedWeight()))
                .chargedWeight(SandboxUtils.nonNullOrEmpty(dto.getChargedWeight()))
                .billedWeight(SandboxUtils.nonNullOrEmpty(dto.getBilledWeight()))
                .action(dto.getAction())
                .charge(SandboxUtils.nonNullOrEmpty(dto.getCharge()))
                .description(dto.getDescription())
                .debitAmount(SandboxUtils.nonNullOrEmpty(dto.getDebitAmount()))
                .creditAmount(SandboxUtils.nonNullOrEmpty(dto.getCreditAmount()))
                .balanceAmount(dto.getBalanceAmount())
                .balanceWeight(dto.getBalanceWeight())
                .volumetricWeight(SandboxUtils.nonNullOrEmpty(dto.getVolumetricWeight()))
                .enteredWeight(SandboxUtils.nonNullOrEmpty(dto.getEnteredWeight()))
                .createdAt(SandboxUtils.formatSql(dto.getCreatedAt()))
                .canShip(dto.isCanShip())
                .build();
    }

    default DiscrepancyListResponse.DiscrepancyItem toDiscrepancyItem(DiscrepancyDto dto) {
        return DiscrepancyListResponse.DiscrepancyItem.builder()
                .id(dto.getId())
                .orderId(dto.getOrderId())
                .awbCode(dto.getAwbCode())
                .enteredWeight(dto.getEnteredWeight())
                .chargedWeight(dto.getChargedWeight())
                .discrepancyAmount(dto.getDiscrepancyAmount())
                .status(dto.getStatus())
                .description(dto.getDescription())
                .createdAt(SandboxUtils.formatSql(dto.getCreatedAt()))
                .build();
    }

    default SandboxEmailLogResponse.EmailItem toEmailItem(EmailNotificationDto dto) {
        return SandboxEmailLogResponse.EmailItem.builder()
                .id(dto.getId())
                .eventType(dto.getEventType())
                .fromEmail(dto.getFromEmail())
                .toEmail(dto.getToEmail())
                .subject(dto.getSubject())
                .bodyPreview(dto.getBodyPreview())
                .referenceId(dto.getReferenceId())
                .status(dto.getStatus())
                .errorMessage(dto.getErrorMessage())
                .sentAt(SandboxUtils.formatSql(dto.getSentAt()))
                .createdAt(SandboxUtils.formatSql(dto.getCreatedAt()))
                .build();
    }
}
