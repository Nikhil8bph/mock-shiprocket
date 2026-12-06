package com.woodmistri.shiprocketmock.config;

import com.woodmistri.shiprocketmock.dtos.common.*;
import com.woodmistri.shiprocketmock.facade.*;
import com.woodmistri.shiprocketmock.util.SandboxUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class SandboxDataInitializer implements ApplicationRunner {

    private final SandboxProperties sandboxProperties;
    private final AuthFacade authFacade;
    private final ChannelFacade channelFacade;
    private final PickupLocationFacade pickupLocationFacade;
    private final CourierFacade courierFacade;
    private final AccountFacade accountFacade;
    private final ProductFacade productFacade;
    private final ListingFacade listingFacade;
    private final OrderFacade orderFacade;
    private final TrackingFacade trackingFacade;
    private final NdrFacade ndrFacade;
    private final InternationalFacade internationalFacade;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        SandboxProperties.Auth authCfg = sandboxProperties.getAuth();
        Long companyId = authCfg.getDefaultCompanyId();
        String companyName = authCfg.getDefaultCompanyName();
        String mailFrom = sandboxProperties.getMail().getFrom() != null && !sandboxProperties.getMail().getFrom().isBlank()
                ? sandboxProperties.getMail().getFrom()
                : authCfg.getDefaultUserEmail();
        String baseUrl = sandboxProperties.getBaseUrl() != null && !sandboxProperties.getBaseUrl().isBlank()
                ? sandboxProperties.getBaseUrl()
                : "http://localhost:8080";
        LocalDateTime now = SandboxUtils.nowIst();

        if (authFacade.findUserByEmail(authCfg.getDefaultUserEmail()).isEmpty()) {
            ApiUserDto user = new ApiUserDto();
            user.setFirstName("Shiprocket");
            user.setLastName("Sandbox");
            user.setEmail(authCfg.getDefaultUserEmail());
            user.setPasswordHash(passwordEncoder.encode(authCfg.getDefaultUserPassword()));
            user.setCompanyId(companyId);
            user.setCompanyName(companyName);
            user.setChannelCreationAllowed(true);
            user.setActive(true);
            authFacade.saveUser(user);
            log.info("Seeded default sandbox API user: {} (companyId={})", authCfg.getDefaultUserEmail(), companyId);
        }

        if (channelFacade.countByCompanyId(companyId) == 0) {
            channelFacade.save(buildChannel(companyId, "CUSTOM", companyName, "CS", "MANUAL", 0));
            channelFacade.save(buildChannel(companyId, "Woodmistri Shopify Store", companyName, "SH", "SHOPIFY", 1));
            channelFacade.save(buildChannel(companyId, "Woodmistri WooCommerce", companyName, "WC", "WOOCOMMERCE", 1));
            log.info("Seeded default channels (CUSTOM, Shopify, WooCommerce) for companyId={}", companyId);
        }

        List<ChannelDto> channels = channelFacade.findByCompanyId(companyId);
        ChannelDto customChannel = channels.isEmpty() ? null : channels.get(0);
        ChannelDto shopifyChannel = channels.size() > 1 ? channels.get(1) : customChannel;
        ChannelDto wooChannel = channels.size() > 2 ? channels.get(2) : customChannel;

        if (pickupLocationFacade.findByCompanyId(companyId).isEmpty()) {
            pickupLocationFacade.save(buildPickup(
                    companyId, "Primary", "PRIMARY_WH", "Sandbox Warehouse", mailFrom, "9999999999",
                    "Plot 42, Okhla Industrial Phase 3", "Near Metro Station",
                    "New Delhi", "Delhi", "110002", "28.5450", "77.2732", "07AAACW1234F1Z5",
                    "Woodmistri Fulfilment", 1));
            pickupLocationFacade.save(buildPickup(
                    companyId, "Mumbai_West_Hub", "BOM_WH_01", "Mumbai West Warehouse", mailFrom, "9820000001",
                    "Unit 14, Saki Vihar Complex, Andheri East", "Near Saki Naka Metro",
                    "Mumbai", "Maharashtra", "400001", "19.1075", "72.8858", "27AAACW1234F1Z2",
                    "Woodmistri West Logistics", 0));
            pickupLocationFacade.save(buildPickup(
                    companyId, "Bengaluru_South_Hub", "BLR_WH_01", "Bengaluru South Warehouse", mailFrom, "9880000002",
                    "80 Feet Road, 4th Block, Koramangala", "Opposite Indoor Stadium",
                    "Bengaluru", "Karnataka", "560034", "12.9279", "77.6245", "29AAACW1234F1Z9",
                    "Woodmistri South Logistics", 0));
            log.info("Seeded 3 pickup warehouses for companyId={}", companyId);
        }

        List<PickupLocationDto> pickups = pickupLocationFacade.findByCompanyId(companyId);
        PickupLocationDto primaryPickup = pickups.isEmpty() ? null : pickups.get(0);
        PickupLocationDto mumbaiPickup = pickups.size() > 1 ? pickups.get(1) : primaryPickup;
        PickupLocationDto blrPickup = pickups.size() > 2 ? pickups.get(2) : primaryPickup;

        if (courierFacade.findAllBlockedPincodes(companyId).isEmpty()) {
            courierFacade.upsertBlockedPincode(companyId, "799001", true);
            courierFacade.upsertBlockedPincode(companyId, "194103", true);
            log.info("Seeded sample blocked pincodes (799001, 194103) for companyId={}", companyId);
        }

        accountFacade.getOrCreateWallet(companyId);

        ProductDto tShirt = null;
        ProductDto mug = null;
        ProductDto headset = null;
        ProductDto wallet = null;

        if (productFacade.countAll() == 0) {
            tShirt = productFacade.save(buildProduct(
                    companyId, "SR-DEMO-SKU-001", "6109", "Woodmistri Demo T-Shirt",
                    "100% Cotton Sandbox Demo T-Shirt", "apparel", "Apparel", "Single", 0,
                    100, 95, 5, 0.4, 25.0, 20.0, 5.0, "L", "Black", "Woodmistri",
                    "250.00", "599.00", false));
            mug = productFacade.save(buildProduct(
                    companyId, "WM-MUG-002", "6912", "Handcrafted Ceramic Mug",
                    "350ml Matte Glazed Stoneware Coffee Mug", "home_kitchen", "Home & Kitchen", "Single", 0,
                    80, 75, 5, 0.35, 14.0, 12.0, 12.0, "350ml", "Ivory", "Woodmistri",
                    "140.00", "349.00", false));
            headset = productFacade.save(buildProduct(
                    companyId, "WM-HEADSET-003", "8518", "Studio Wireless Headphones",
                    "Bluetooth 5.3 ANC Over-Ear Headset", "electronics", "Electronics", "Single", 0,
                    40, 38, 2, 0.65, 22.0, 19.0, 10.0, "Standard", "Charcoal", "Woodmistri Audio",
                    "1250.00", "2499.00", true));
            wallet = productFacade.save(buildProduct(
                    companyId, "WM-WALLET-004", "4202", "Full-Grain Leather Wallet",
                    "RFID Protected Bi-Fold Tan Leather Wallet", "accessories", "Accessories", "Single", 0,
                    60, 60, 0, 0.25, 14.0, 11.0, 4.0, "Standard", "Tan", "Woodmistri",
                    "550.00", "1299.00", false));
            productFacade.save(buildProduct(
                    companyId, "WM-COMBO-GIFT-005", "6109", "Festive T-Shirt & Mug Combo",
                    "Bundled Cotton T-Shirt and Ceramic Mug Gift Box", "gift_sets", "Gift Sets", "Combo", 1,
                    25, 25, 0, 0.8, 30.0, 24.0, 14.0, "L", "Black/Ivory", "Woodmistri",
                    "380.00", "899.00", false));
            log.info("Seeded 5 sample products (including Combo SKU) for companyId={}", companyId);
        } else {
            tShirt = productFacade.findByCompanyIdAndSku(companyId, "SR-DEMO-SKU-001").orElse(null);
            mug = productFacade.findByCompanyIdAndSku(companyId, "WM-MUG-002").orElse(null);
            headset = productFacade.findByCompanyIdAndSku(companyId, "WM-HEADSET-003").orElse(null);
            wallet = productFacade.findByCompanyIdAndSku(companyId, "WM-WALLET-004").orElse(null);
        }

        if (listingFacade.countAll() == 0) {
            listingFacade.save(buildListing(
                    companyId, customChannel, "CH-PROD-1001", "Woodmistri Demo T-Shirt",
                    "SR-DEMO-SKU-001", "CH-DEMO-SKU-001", "599.00", 95, "Apparel",
                    tShirt != null ? tShirt.getId() : null, tShirt != null));
            listingFacade.save(buildListing(
                    companyId, shopifyChannel, "SH-PROD-1003", "Studio Wireless Headphones",
                    "WM-HEADSET-003", "SH-HEADSET-003", "2499.00", 38, "Electronics",
                    headset != null ? headset.getId() : null, headset != null));
            listingFacade.save(buildListing(
                    companyId, wooChannel, "WC-PROD-1004", "Full-Grain Leather Wallet",
                    "WM-WALLET-004", "WC-WALLET-004", "1299.00", 60, "Accessories",
                    wallet != null ? wallet.getId() : null, wallet != null));
            // Keep an unmapped listing inserted last so id-DESC default page[0] exposes an unmapped item immediately
            listingFacade.save(buildListing(
                    companyId, customChannel, "CH-PROD-1002", "Unmapped Ceramic Mug",
                    "UNMAPPED-MUG-002", "CH-MUG-002", "349.00", 50, "Home & Kitchen",
                    null, false));
            log.info("Seeded 4 mapped & unmapped channel listings for companyId={}", companyId);
        }

        OrderDto ndrLinkedOrder = null;
        OrderDto deliveredOrder = null;

        if (orderFacade.countAll() == 0) {
            // 1. Delivered domestic forward order
            OrderDto o1 = buildForwardOrder(
                    companyId, companyName, customChannel, primaryPickup,
                    "SEED-ORD-1001", "2026-12-01 10:15:00",
                    "Ananya", "Verma", "45 MG Road, Indiranagar", "New Delhi", "560001", "Karnataka", "India",
                    "ananya@example.com", "9810000101", "Prepaid", "599.00", 0.4, 25.0, 20.0, 5.0,
                    "DELIVERED", 7, "SR_STANDARD", 0, false);
            o1.getItems().add(buildOrderItem(tShirt, "Woodmistri Demo T-Shirt", "SR-DEMO-SKU-001", "6109", 1, "599.00", "DELIVERED", false));
            ShipmentDto s1 = buildShipment(companyId, customChannel, "19040000000101", 10L, "Delhivery Air",
                    "DELIVERED", 7, 0, 0, 0.4, 25.0, 20.0, 5.0, 0, "68.00",
                    now.minusDays(4), now.minusDays(3), now.minusDays(1), baseUrl);
            s1.setPod("Instant");
            s1.setPodStatus("POD Signed by Ananya");
            deliveredOrder = orderFacade.createOrderWithShipment(o1, s1);
            Long s1Id = deliveredOrder.getShipments().get(0).getId();
            trackingFacade.recordActivity(s1Id, "19040000000101", "MANIFESTED", "6", "Manifested", "Shipment Manifested at Okhla Hub", "New Delhi, DL");
            trackingFacade.recordActivity(s1Id, "19040000000101", "PICKED_UP", "18", "In Transit", "Picked up by Delhivery Air", "Delhi Gateway, DL");
            trackingFacade.recordActivity(s1Id, "19040000000101", "IN_TRANSIT", "18", "In Transit", "Arrived at Bengaluru Sortation Facility", "Bengaluru, KA");
            trackingFacade.recordActivity(s1Id, "19040000000101", "OFD", "17", "Out For Delivery", "Out for delivery with executive Rajesh", "Bengaluru, KA");
            trackingFacade.recordActivity(s1Id, "19040000000101", "DLVD", "7", "Delivered", "Delivered to consignee", "Bengaluru, KA");

            // 2. Active NDR COD order (linked with seeded NDR case below)
            OrderDto o2 = buildForwardOrder(
                    companyId, companyName, customChannel, primaryPickup,
                    "SEED-ORD-1002", "2026-12-03 14:30:00",
                    "Demo", "Buyer", "B-14 Sector 18", "Noida", "201301", "Uttar Pradesh", "India",
                    "buyer@example.com", "9876543210", "COD", "599.00", 0.5, 25.0, 20.0, 6.0,
                    "OUT FOR DELIVERY", 17, "SR_STANDARD", 0, false);
            o2.getItems().add(buildOrderItem(tShirt, "Woodmistri Demo T-Shirt", "SR-DEMO-SKU-001", "6109", 1, "599.00", "OUT FOR DELIVERY", false));
            ShipmentDto s2 = buildShipment(companyId, customChannel, "19040000000001", 43L, "Delhivery Surface",
                    "OUT FOR DELIVERY", 17, 0, 0, 0.5, 25.0, 20.0, 6.0, 1, "54.00",
                    now.minusDays(2), now.minusDays(1), null, baseUrl);
            ndrLinkedOrder = orderFacade.createOrderWithShipment(o2, s2);
            Long s2Id = ndrLinkedOrder.getShipments().get(0).getId();
            trackingFacade.recordActivity(s2Id, "19040000000001", "MANIFESTED", "6", "Manifested", "Shipment Manifested", "New Delhi, DL");
            trackingFacade.recordActivity(s2Id, "19040000000001", "IN_TRANSIT", "18", "In Transit", "Dispatched to Noida Delivery Centre", "Noida, UP");
            trackingFacade.recordActivity(s2Id, "19040000000001", "NDR", "21", "Undelivered", "Delivery attempted - Customer Not Available", "Noida Sector 18, UP");

            // 3. Pickup scheduled order from Mumbai hub
            OrderDto o3 = buildForwardOrder(
                    companyId, companyName, shopifyChannel, mumbaiPickup,
                    "SEED-ORD-1003", "2026-12-04 11:00:00",
                    "Kabir", "Mehta", "18 Koregaon Park Lane 4", "Pune", "411001", "Maharashtra", "India",
                    "kabir.mehta@example.com", "9822000103", "Prepaid", "1299.00", 0.3, 14.0, 11.0, 4.0,
                    "PICKUP SCHEDULED", 3, "SR_STANDARD", 0, false);
            o3.getItems().add(buildOrderItem(wallet, "Full-Grain Leather Wallet", "WM-WALLET-004", "4202", 1, "1299.00", "PICKUP SCHEDULED", false));
            ShipmentDto s3 = buildShipment(companyId, shopifyChannel, "19040000000103", 51L, "Xpressbees Surface",
                    "PICKUP SCHEDULED", 3, 0, 0, 0.3, 14.0, 11.0, 4.0, 0, "49.00",
                    now.minusHours(12), null, null, baseUrl);
            s3.setPickupGenerated(true);
            s3.setPickupTokenNumber("PKP-BOM-900103");
            s3.setPickupScheduledDate(SandboxUtils.formatSqlNow());
            OrderDto savedO3 = orderFacade.createOrderWithShipment(o3, s3);
            Long s3Id = savedO3.getShipments().get(0).getId();
            trackingFacade.recordActivity(s3Id, "19040000000103", "AWB_ASSIGNED", "1", "AWB Assigned", "AWB assigned for Xpressbees Surface", "Mumbai, MH");
            trackingFacade.recordActivity(s3Id, "19040000000103", "PKP_SCHED", "3", "Pickup Scheduled", "Pickup queued at Mumbai_West_Hub", "Mumbai, MH");

            // 4. New unassigned order ready for serviceability / AWB tests
            OrderDto o4 = buildForwardOrder(
                    companyId, companyName, shopifyChannel, blrPickup,
                    "SEED-ORD-1004", "2026-12-05 09:20:00",
                    "Divya", "Nair", "22 Anna Salai", "Chennai", "600002", "Tamil Nadu", "India",
                    "divya.nair@example.com", "9840000104", "COD", "2499.00", 0.65, 22.0, 19.0, 10.0,
                    "NEW", 1, "SR_STANDARD", 0, false);
            o4.getItems().add(buildOrderItem(headset, "Studio Wireless Headphones", "WM-HEADSET-003", "8518", 1, "2499.00", "NEW", true));
            ShipmentDto s4 = buildShipment(companyId, shopifyChannel, "", null, "",
                    "NEW", 1, 0, 0, 0.65, 22.0, 19.0, 10.0, 1, "0.00",
                    null, null, null, baseUrl);
            orderFacade.createOrderWithShipment(o4, s4);

            // 5. Return order with QC enabled
            OrderDto o5 = buildReturnOrder(
                    companyId, companyName, customChannel, primaryPickup,
                    "SEED-RET-2001", "2026-12-04 16:00:00",
                    "Sonia", "Kapoor", "78 Marine Drive", "Mumbai", "400001", "Maharashtra", "India",
                    "sonia@example.com", "9820000201", "349.00", 0.35, 14.0, 12.0, 12.0);
            o5.getItems().add(buildOrderItem(mug, "Handcrafted Ceramic Mug", "WM-MUG-002", "6912", 1, "349.00", "RETURN PENDING", true));
            ShipmentDto s5 = buildShipment(companyId, customChannel, "", 125L, "Xpressbees Reverse",
                    "RETURN PENDING", 21, 1, 0, 0.35, 14.0, 12.0, 12.0, 0, "79.00",
                    now.minusDays(1), null, null, baseUrl);
            s5.setReturnAwbCode("19040000000201");
            OrderDto savedO5 = orderFacade.createOrderWithShipment(o5, s5);
            trackingFacade.recordActivity(savedO5.getShipments().get(0).getId(), "19040000000201",
                    "RVP_INIT", "21", "Return Pending", "Reverse pickup scheduled with QC check", "Mumbai, MH");

            // 6. International export order (USD -> US)
            OrderDto o6 = buildForwardOrder(
                    companyId, companyName, wooChannel, primaryPickup,
                    "SEED-INTL-3001", "2026-12-02 18:45:00",
                    "Michael", "Carter", "350 Fifth Avenue, Suite 2100", "New York", "10118", "New York", "United States",
                    "m.carter@example.com", "12125550199", "Prepaid", "149.00", 0.65, 22.0, 19.0, 10.0,
                    "IN TRANSIT", 6, "SRX_PREMIUM", 1, false);
            o6.setCurrency("USD");
            o6.setShippingIsdCode("+1");
            o6.getItems().add(buildOrderItem(headset, "Studio Wireless Headphones", "WM-HEADSET-003", "8518", 1, "149.00", "IN TRANSIT", false));
            ShipmentDto s6 = buildShipment(companyId, wooChannel, "19040000000301", 140L, "SRX Premium",
                    "IN TRANSIT", 6, 0, 1, 0.65, 22.0, 19.0, 10.0, 0, "829.00",
                    now.minusDays(3), now.minusDays(2), null, baseUrl);
            OrderDto savedO6 = orderFacade.createOrderWithShipment(o6, s6);
            Long s6Id = savedO6.getShipments().get(0).getId();
            trackingFacade.recordActivity(s6Id, "19040000000301", "INTL_MAN", "6", "Manifested", "International export bag sealed", "Delhi IGI Hub, IN");
            trackingFacade.recordActivity(s6Id, "19040000000301", "CUSTOMS_CLR", "18", "Customs Cleared", "Export customs clearance completed", "JFK Gateway, US");

            log.info("Seeded 6 sample orders (domestic lifecycle, return, and international) for companyId={}", companyId);
        }

        if (ndrFacade.countAll() == 0) {
            NdrCaseDto ndr = new NdrCaseDto();
            ndr.setShipmentId(ndrLinkedOrder != null && !ndrLinkedOrder.getShipments().isEmpty()
                    ? ndrLinkedOrder.getShipments().get(0).getId() : 1L);
            ndr.setOrderId(ndrLinkedOrder != null ? ndrLinkedOrder.getId() : 1L);
            ndr.setCustomerName("Demo Buyer");
            ndr.setCustomerEmail("buyer@example.com");
            ndr.setCustomerPhone("9876543210");
            ndr.setCustomerAddress("B-14 Sector 18");
            ndr.setCustomerCity("Noida");
            ndr.setCustomerState("Uttar Pradesh");
            ndr.setCustomerPincode("201301");
            ndr.setPaymentStatus("COD");
            ndr.setStatus("Action Required");
            ndr.setStatusCode(1);
            ndr.setPaymentMethod("cod");
            ndr.setReason("Customer Not Available");
            ndr.setAttempts(1);
            ndr.setNdrRaisedAt(SandboxUtils.formatSqlNow());
            ndr.setCourier("Delhivery Surface");
            ndr.setAwbCode("19040000000001");
            ndr.setEscalationStatus("OPEN");
            ndr.setProductName("Woodmistri Demo T-Shirt");
            ndr.setProductPrice("599.00");
            ndr.setShipmentChannelId(customChannel != null ? customChannel.getId() : 1L);

            NdrHistoryDto history = new NdrHistoryDto();
            history.setNdrReason("Customer Not Available");
            history.setActionBy(3);
            history.setNdrAttempt(1);
            history.setMedium("API");
            history.setNdrPushStatus(0);
            history.setActionTaken("NDR Raised");
            history.setComment("Initial delivery attempt failed - consignee unreachable");
            history.setSmsResponse("Pending buyer response");
            history.setNdrRaisedAt(SandboxUtils.formatSqlNow());
            ndrFacade.createWithHistory(ndr, history);
            log.info("Seeded linked NDR case for AWB 19040000000001");
        }

        if (accountFacade.countStatementsByCompanyId(companyId) == 0) {
            accountFacade.saveStatement(buildStatement(
                    companyId, "TXN-SEED-RECH-001", "", "", "", "0.00",
                    "RECHARGE", "0.00", "Sandbox Initial Wallet Recharge", "", "11000.00", "11000.00", now.minusDays(5)));
            accountFacade.saveStatement(buildStatement(
                    companyId, "TXN-SEED-SHP-002",
                    deliveredOrder != null ? String.valueOf(deliveredOrder.getId()) : "1",
                    "SEED-ORD-1001", "19040000000101", "0.40",
                    "DEBIT", "68.00", "Freight charge for AWB 19040000000101", "68.00", "", "10932.00", now.minusDays(4)));
            accountFacade.saveStatement(buildStatement(
                    companyId, "TXN-SEED-SHP-003",
                    ndrLinkedOrder != null ? String.valueOf(ndrLinkedOrder.getId()) : "2",
                    "SEED-ORD-1002", "19040000000001", "0.50",
                    "DEBIT", "54.00", "Freight charge for AWB 19040000000001", "54.00", "", "10878.00", now.minusDays(2)));
            accountFacade.saveStatement(buildStatement(
                    companyId, "TXN-SEED-SHP-004", "3", "SEED-ORD-1003", "19040000000103", "0.30",
                    "DEBIT", "49.00", "Freight charge for AWB 19040000000103", "49.00", "", "10829.00", now.minusDays(1)));
            accountFacade.saveStatement(buildStatement(
                    companyId, "TXN-SEED-INTL-005", "6", "SEED-INTL-3001", "19040000000301", "0.65",
                    "DEBIT", "829.00", "International freight charge for AWB 19040000000301", "829.00", "", "10000.00", now.minusHours(18)));
            log.info("Seeded balanced wallet statement ledger (closing 10000.00) for companyId={}", companyId);
        }

        if (accountFacade.countDiscrepanciesByCompanyId(companyId) == 0) {
            DiscrepancyDto disc = new DiscrepancyDto();
            disc.setCompanyId(companyId);
            disc.setOrderId(deliveredOrder != null ? deliveredOrder.getId() : 1L);
            disc.setAwbCode("19040000000101");
            disc.setEnteredWeight(0.4);
            disc.setChargedWeight(1.0);
            disc.setDiscrepancyAmount(new BigDecimal("42.00"));
            disc.setStatus("OPEN");
            disc.setDescription("Courier volumetric weight audit variance (+0.60 kg)");
            disc.setCreatedAt(now.minusDays(1));
            accountFacade.saveDiscrepancy(disc);
            log.info("Seeded sample weight discrepancy for AWB 19040000000101");
        }

        if (internationalFacade.countKycByCompanyId(companyId) == 0) {
            InternationalKycDto kyc = new InternationalKycDto();
            kyc.setCompanyId(companyId);
            kyc.setOrganizationType("Private Limited");
            kyc.setIpAddress("127.0.0.1");
            kyc.setDocumentsCount(2);
            kyc.setStatus("APPROVED");
            kyc.setCreatedAt(now.minusDays(10));
            internationalFacade.saveKyc(kyc);
        }

        if (internationalFacade.countBankDetailsByCompanyId(companyId) == 0) {
            BankDetailDto bank = new BankDetailDto();
            bank.setCompanyId(companyId);
            bank.setBankAccountType("current");
            bank.setBeneficiaryName(companyName);
            bank.setBankIfscCode("HDFC0001234");
            bank.setBankAccountNumber("50200012345678");
            bank.setStatus("VERIFIED");
            bank.setCreatedAt(now.minusDays(10));
            internationalFacade.saveBankDetails(bank);
        }
    }

    private ChannelDto buildChannel(Long companyId, String name, String brandName, String code, String baseName, int ordersSync) {
        ChannelDto channel = new ChannelDto();
        channel.setCompanyId(companyId);
        channel.setName(name);
        channel.setBrandName(brandName);
        channel.setBaseChannelCode(code);
        channel.setBaseChannelName(baseName);
        channel.setStatusCode(1);
        channel.setStatus("Active");
        channel.setConnection(1);
        channel.setOrdersSync(ordersSync);
        channel.setInventorySync(1);
        channel.setCatalogSync(1);
        return channel;
    }

    private PickupLocationDto buildPickup(
            Long companyId, String pickupLocation, String pickupCode, String name,
            String email, String phone, String address, String address2,
            String city, String state, String pinCode, String lat, String lng,
            String gstin, String vendorName, int primaryFlag) {
        PickupLocationDto dto = new PickupLocationDto();
        dto.setCompanyId(companyId);
        dto.setPickupLocation(pickupLocation);
        dto.setPickupCode(pickupCode);
        dto.setName(name);
        dto.setEmail(email);
        dto.setPhone(phone);
        dto.setAddress(address);
        dto.setAddress2(address2);
        dto.setCity(city);
        dto.setState(state);
        dto.setCountry("India");
        dto.setPinCode(pinCode);
        dto.setLat(lat);
        dto.setLng(lng);
        dto.setGstin(gstin);
        dto.setAddressType("warehouse");
        dto.setVendorName(vendorName);
        dto.setStatus(2);
        dto.setPhoneVerified(1);
        dto.setIsPrimaryLocation(primaryFlag);
        return dto;
    }

    private ProductDto buildProduct(
            Long companyId, String sku, String hsn, String name, String description,
            String categoryCode, String categoryName, String type, int isCombo,
            int totalQty, int availQty, int blockedQty, double weight,
            double l, double w, double h, String size, String color, String brand,
            String costPrice, String mrp, boolean qcEnabled) {
        ProductDto p = new ProductDto();
        p.setCompanyId(companyId);
        p.setSku(sku);
        p.setHsn(hsn);
        p.setName(name);
        p.setDescription(description);
        p.setCategoryCode(categoryCode);
        p.setCategoryName(categoryName);
        p.setType(type);
        p.setIsCombo(isCombo);
        p.setTotalQuantity(totalQty);
        p.setAvailableQuantity(availQty);
        p.setBlockedQuantity(blockedQty);
        p.setWeight(weight);
        p.setLengthCm(l);
        p.setWidthCm(w);
        p.setHeightCm(h);
        p.setSize(size);
        p.setCostPrice(new BigDecimal(costPrice));
        p.setMrp(new BigDecimal(mrp));
        p.setTaxCode("5");
        p.setLowStock(10);
        p.setColor(color);
        p.setBrand(brand);
        p.setStatus("ACTIVE");
        p.setQcEnabled(qcEnabled);
        return p;
    }

    private ListingDto buildListing(
            Long companyId, ChannelDto ch, String channelProductId, String title,
            String sku, String channelSku, String price, int qty, String categoryName,
            Long productId, boolean mapped) {
        ListingDto l = new ListingDto();
        l.setCompanyId(companyId);
        l.setChannelId(ch != null ? ch.getId() : 1L);
        l.setChannelName(ch != null ? ch.getName() : "CUSTOM");
        l.setBaseChannelCode(ch != null ? ch.getBaseChannelCode() : "CS");
        l.setChannelProductId(channelProductId);
        l.setTitle(title);
        l.setSku(sku);
        l.setChannelSku(channelSku);
        l.setPrice(new BigDecimal(price));
        l.setQuantity(qty);
        l.setInventory(qty);
        l.setProductId(productId);
        l.setMapped(mapped);
        l.setCategoryName(categoryName);
        return l;
    }

    private OrderDto buildForwardOrder(
            Long companyId, String companyName, ChannelDto ch, PickupLocationDto pickup,
            String channelOrderId, String orderDate, String firstName, String lastName,
            String address, String city, String pincode, String state, String country,
            String email, String phone, String paymentMethod, String total,
            double weight, double l, double b, double h,
            String status, int statusCode, String shippingMethod, int isInternational, boolean isReturn) {
        OrderDto o = new OrderDto();
        o.setCompanyId(companyId);
        o.setCompanyName(companyName);
        o.setChannelId(ch != null ? ch.getId() : 1L);
        o.setChannelName(ch != null ? ch.getName() : "CUSTOM");
        o.setBaseChannelCode(ch != null ? ch.getBaseChannelCode() : "CS");
        o.setChannelOrderId(channelOrderId);
        o.setOrderDate(orderDate);
        o.setPickupLocation(pickup != null ? pickup.getPickupLocation() : "Primary");
        o.setPickupLocationId(pickup != null ? pickup.getId() : 1L);
        o.setPickupPincode(pickup != null ? pickup.getPinCode() : "110002");
        o.setBillingCustomerName(firstName);
        o.setBillingLastName(lastName);
        o.setBillingAddress(address);
        o.setBillingCity(city);
        o.setBillingPincode(pincode);
        o.setBillingState(state);
        o.setBillingCountry(country);
        o.setBillingEmail(email);
        o.setBillingPhone(phone);
        o.setShippingIsBilling(true);
        o.setShippingCustomerName(firstName);
        o.setShippingLastName(lastName);
        o.setShippingAddress(address);
        o.setShippingCity(city);
        o.setShippingPincode(pincode);
        o.setShippingState(state);
        o.setShippingCountry(country);
        o.setShippingEmail(email);
        o.setShippingPhone(phone);
        o.setPaymentMethod(paymentMethod);
        o.setSubTotal(new BigDecimal(total));
        o.setTotal(new BigDecimal(total));
        o.setWeightKg(weight);
        o.setLengthCm(l);
        o.setBreadthCm(b);
        o.setHeightCm(h);
        o.setStatus(status);
        o.setStatusCode(statusCode);
        o.setSubStatus("");
        o.setMasterStatus("");
        o.setShippingMethod(shippingMethod);
        o.setIsInternational(isInternational);
        o.setReturnOrder(isReturn);
        return o;
    }

    private OrderDto buildReturnOrder(
            Long companyId, String companyName, ChannelDto ch, PickupLocationDto warehouse,
            String channelOrderId, String orderDate, String custFirst, String custLast,
            String custAddr, String custCity, String custPin, String custState, String custCountry,
            String custEmail, String custPhone, String total,
            double weight, double l, double b, double h) {
        OrderDto o = new OrderDto();
        o.setCompanyId(companyId);
        o.setCompanyName(companyName);
        o.setChannelId(ch != null ? ch.getId() : 1L);
        o.setChannelName(ch != null ? ch.getName() : "CUSTOM");
        o.setBaseChannelCode(ch != null ? ch.getBaseChannelCode() : "CS");
        o.setChannelOrderId(channelOrderId);
        o.setOrderDate(orderDate);
        o.setPickupLocation(warehouse != null ? warehouse.getPickupLocation() : "Primary");
        o.setPickupLocationId(warehouse != null ? warehouse.getId() : 1L);
        o.setPickupCustomerName(custFirst);
        o.setPickupLastName(custLast);
        o.setPickupAddress(custAddr);
        o.setPickupCity(custCity);
        o.setPickupPincode(custPin);
        o.setPickupState(custState);
        o.setPickupCountry(custCountry);
        o.setPickupEmail(custEmail);
        o.setPickupPhone(custPhone);
        o.setShippingCustomerName(warehouse != null ? warehouse.getName() : "Sandbox Warehouse");
        o.setShippingAddress(warehouse != null ? warehouse.getAddress() : "Plot 42, Okhla Industrial Phase 3");
        o.setShippingCity(warehouse != null ? warehouse.getCity() : "New Delhi");
        o.setShippingPincode(warehouse != null ? warehouse.getPinCode() : "110002");
        o.setShippingState(warehouse != null ? warehouse.getState() : "Delhi");
        o.setShippingCountry("India");
        o.setShippingEmail(warehouse != null ? warehouse.getEmail() : "sandbox@shiprocket.local");
        o.setShippingPhone(warehouse != null ? warehouse.getPhone() : "9999999999");
        o.setPaymentMethod("Prepaid");
        o.setSubTotal(new BigDecimal(total));
        o.setTotal(new BigDecimal(total));
        o.setWeightKg(weight);
        o.setLengthCm(l);
        o.setBreadthCm(b);
        o.setHeightCm(h);
        o.setStatus("RETURN PENDING");
        o.setStatusCode(21);
        o.setReturnOrder(true);
        o.setReturnReason("Size/color mismatch");
        o.setShippingMethod("SR_REVERSE");
        return o;
    }

    private OrderItemDto buildOrderItem(
            ProductDto product, String name, String sku, String hsn,
            int units, String price, String status, boolean qcEnable) {
        OrderItemDto item = new OrderItemDto();
        item.setProductId(product != null ? product.getId() : null);
        item.setName(name);
        item.setSku(sku);
        item.setChannelSku(sku);
        item.setHsn(hsn);
        item.setUnits(units);
        item.setSellingPrice(new BigDecimal(price));
        item.setStatus(status);
        item.setMapped(product != null);
        item.setQcEnable(qcEnable);
        if (qcEnable && product != null) {
            item.setQcBrand(product.getBrand());
            item.setQcColor(product.getColor());
            item.setQcProductName(product.getName());
        }
        return item;
    }

    private ShipmentDto buildShipment(
            Long companyId, ChannelDto ch, String awbCode, Long courierId, String courierName,
            String status, int statusCode, int isReturn, int isInternational,
            double weight, double l, double b, double h, int cod, String freightCharge,
            LocalDateTime awbDate, LocalDateTime shippedDate, LocalDateTime deliveredDate, String baseUrl) {
        ShipmentDto s = new ShipmentDto();
        s.setCompanyId(companyId);
        s.setChannelId(ch != null ? ch.getId() : 1L);
        s.setAwbCode(awbCode);
        s.setCourierCompanyId(courierId);
        s.setCourierName(courierName);
        s.setStatus(status);
        s.setStatusCode(statusCode);
        s.setIsReturn(isReturn);
        s.setIsInternational(isInternational);
        s.setWeight(weight);
        s.setVolumetricWeight(Math.round(((l * b * h) / 5000.0) * 100.0) / 100.0);
        s.setLengthCm(l);
        s.setBreadthCm(b);
        s.setHeightCm(h);
        s.setDimensions(l + "x" + b + "x" + h);
        s.setCod(cod);
        s.setFreightCharge(new BigDecimal(freightCharge));
        s.setAwbAssignedDate(awbDate);
        s.setShippedDate(shippedDate);
        s.setDeliveredDate(deliveredDate);
        s.setEtd("2026-12-08 18:00:00");
        if (awbCode != null && !awbCode.isBlank()) {
            s.setLabelGenerated(true);
            s.setManifestGenerated(true);
            s.setLabelUrl(baseUrl + "/v1/external/sandbox/documents/label/1");
            s.setManifestUrl(baseUrl + "/v1/external/sandbox/documents/manifest/1");
            s.setInvoiceUrl(baseUrl + "/v1/external/sandbox/documents/invoice/1");
        }
        return s;
    }

    private WalletStatementDto buildStatement(
            Long companyId, String txnId, String orderId, String channelOrderId,
            String awbCode, String weight, String action, String charge, String desc,
            String debit, String credit, String balance, LocalDateTime createdAt) {
        WalletStatementDto stmt = new WalletStatementDto();
        stmt.setCompanyId(companyId);
        stmt.setTransactionId(txnId);
        stmt.setOrderId(orderId);
        stmt.setChannelOrderId(channelOrderId);
        stmt.setAwbCode(awbCode);
        stmt.setAppliedWeight(weight);
        stmt.setChargedWeight(weight);
        stmt.setBilledWeight(weight);
        stmt.setVolumetricWeight(weight);
        stmt.setEnteredWeight(weight);
        stmt.setAction(action);
        stmt.setCharge(charge);
        stmt.setDescription(desc);
        stmt.setDebitAmount(debit);
        stmt.setCreditAmount(credit);
        stmt.setBalanceAmount(balance);
        stmt.setCanShip(true);
        stmt.setCreatedAt(createdAt);
        return stmt;
    }
}
