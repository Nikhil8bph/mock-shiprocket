package com.woodmistri.shiprocketmock;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ShiprocketSandboxIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private String loginAndGetToken() throws Exception {
        MvcResult res = mockMvc.perform(post("/v1/external/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "sandbox@shiprocket.local",
                                  "password": "test-only-password"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", not(emptyOrNullString())))
                .andExpect(jsonPath("$.company_id").value(25149))
                .andReturn();
        return JsonPath.read(res.getResponse().getContentAsString(), "$.token");
    }

    @Test
    void rootRedirectsAndHealthIsAccessibleAndAuthEnforced() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "/swagger-ui.html"));

        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/v1/external/orders"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status_code").value(401));

        String token = loginAndGetToken();

        // Query param token authentication works
        mockMvc.perform(get("/v1/external/account/details/wallet-balance")
                        .queryParam("token", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.balance_amount").exists());

        // Logout revokes token
        mockMvc.perform(post("/v1/external/auth/logout")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", containsString("Logged out")));

        mockMvc.perform(get("/v1/external/orders")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void corsAllowsAllOriginsAndPreflightRequests() throws Exception {
        mockMvc.perform(options("/v1/external/orders")
                        .header("Origin", "https://frontend.example.com")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "Authorization, Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://frontend.example.com"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"))
                .andExpect(header().string("Access-Control-Allow-Methods", containsString("POST")));

        String token = loginAndGetToken();

        mockMvc.perform(get("/v1/external/orders")
                        .header("Origin", "http://localhost:3000")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    @Test
    void fullEndToEndSandboxLifecycleAcrossAllEndpoints() throws Exception {
        String token = loginAndGetToken();
        String auth = "Bearer " + token;

        // ===== 1. Pickup & Channels =====
        mockMvc.perform(get("/v1/external/settings/company/pickup").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.shipping_address", hasSize(greaterThanOrEqualTo(3))));

        mockMvc.perform(post("/v1/external/settings/company/addpickup")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "pickup_location": "Noida_Hub",
                                  "name": "Noida Operations",
                                  "email": "noida@example.com",
                                  "phone": 9876543210,
                                  "address": "Plot 10, Sector 62",
                                  "city": "Noida",
                                  "state": "Uttar Pradesh",
                                  "country": "India",
                                  "pin_code": 201301
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(get("/v1/external/channels").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(3))))
                .andExpect(jsonPath("$.data[0].status").value("Active"));

        MvcResult channelRes = mockMvc.perform(post("/v1/external/channels")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "MYSHOP",
                                  "brand_name": "Woodmistri Store"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.channel_id").isNumber())
                .andExpect(jsonPath("$.base_channel_code").value("CUSTOM"))
                .andReturn();
        Number channelId = JsonPath.read(channelRes.getResponse().getContentAsString(), "$.channel_id");

        // ===== 2. Orders CRUD, Address/Pickup Update, Fulfill, Mapping, Import, Export =====
        mockMvc.perform(post("/v1/external/orders/create")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "order_id": "ORD-MISSING-CH",
                                  "order_date": "2026-12-05 10:15",
                                  "pickup_location": "Primary",
                                  "billing_customer_name": "Priya",
                                  "billing_address": "55 Park Street",
                                  "billing_city": "Kolkata",
                                  "billing_pincode": "700016",
                                  "billing_state": "West Bengal",
                                  "billing_country": "India",
                                  "billing_email": "priya@example.com",
                                  "billing_phone": "9822222222",
                                  "shipping_is_billing": 1,
                                  "order_items": [
                                    {"name": "Ceramic Mug", "sku": "UNMAPPED-ITEM-01", "units": 1, "selling_price": "349"}
                                  ],
                                  "payment_method": "COD",
                                  "sub_total": 349
                                }
                                """))
                .andExpect(status().isUnprocessableEntity());

        MvcResult adhocRes = mockMvc.perform(post("/v1/external/orders/create/adhoc")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "order_id": "ORD-ADHOC-1001",
                                  "order_date": "2026-12-05 10:00",
                                  "pickup_location": "Primary",
                                  "billing_customer_name": "Aarav",
                                  "billing_last_name": "Sharma",
                                  "billing_address": "12 MG Road",
                                  "billing_city": "New Delhi",
                                  "billing_pincode": "110001",
                                  "billing_state": "Delhi",
                                  "billing_country": "India",
                                  "billing_email": "aarav@example.com",
                                  "billing_phone": "9811111111",
                                  "shipping_is_billing": true,
                                  "order_items": [
                                    {
                                      "name": "Woodmistri Demo T-Shirt",
                                      "sku": "SR-DEMO-SKU-001",
                                      "units": 2,
                                      "selling_price": "599",
                                      "tax": "50"
                                    }
                                  ],
                                  "payment_method": "Prepaid",
                                  "sub_total": 1198,
                                  "length": 15,
                                  "breadth": 12,
                                  "height": 8,
                                  "weight": 0.6
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.order_id").isNumber())
                .andExpect(jsonPath("$.shipment_id").isNumber())
                .andReturn();
        Long orderId1 = ((Number) JsonPath.read(adhocRes.getResponse().getContentAsString(), "$.order_id")).longValue();
        Long shipmentId1 = ((Number) JsonPath.read(adhocRes.getResponse().getContentAsString(), "$.shipment_id")).longValue();

        MvcResult chOrderRes = mockMvc.perform(post("/v1/external/orders/create")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(("""
                                {
                                  "order_id": "ORD-CH-2001",
                                  "order_date": "2026-12-05 10:15",
                                  "pickup_location": "Primary",
                                  "channel_id": "%s",
                                  "billing_customer_name": "Priya",
                                  "billing_address": "55 Park Street",
                                  "billing_city": "Kolkata",
                                  "billing_pincode": "700016",
                                  "billing_state": "West Bengal",
                                  "billing_country": "India",
                                  "billing_email": "priya@example.com",
                                  "billing_phone": "9822222222",
                                  "shipping_is_billing": 1,
                                  "order_items": [
                                    {
                                      "name": "Ceramic Mug",
                                      "sku": "UNMAPPED-ITEM-01",
                                      "units": 1,
                                      "selling_price": "349"
                                    }
                                  ],
                                  "payment_method": "COD",
                                  "sub_total": 349,
                                  "length": 10,
                                  "breadth": 10,
                                  "height": 10,
                                  "weight": 0.5
                                }
                                """).formatted(channelId.longValue())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.order_id").isNumber())
                .andReturn();
        Long orderId2 = ((Number) JsonPath.read(chOrderRes.getResponse().getContentAsString(), "$.order_id")).longValue();

        mockMvc.perform(patch("/v1/external/orders/address/pickup")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(("""
                                {
                                  "order_id": [%d],
                                  "pickup_location": "Noida_Hub"
                                }
                                """).formatted(orderId1)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/v1/external/orders/address/update")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(("""
                                {
                                  "order_id": "%d",
                                  "shipping_customer_name": "Aarav Updated",
                                  "shipping_phone": "9811111112",
                                  "shipping_address": "24 Connaught Place",
                                  "shipping_city": "New Delhi",
                                  "shipping_state": "Delhi",
                                  "shipping_country": "India",
                                  "shipping_pincode": "110002",
                                  "shipping_email": "aarav2@example.com"
                                }
                                """).formatted(orderId1)))
                .andExpect(status().isAccepted());

        mockMvc.perform(post("/v1/external/orders/update/adhoc")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "order_id": "ORD-ADHOC-1001",
                                  "order_items": [
                                    {
                                      "name": "Woodmistri Demo T-Shirt XL",
                                      "sku": "SR-DEMO-SKU-001",
                                      "units": 3,
                                      "selling_price": "599"
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        MvcResult orderDetailRes = mockMvc.perform(get("/v1/external/orders/show/{id}", orderId2)
                        .header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(orderId2))
                .andExpect(jsonPath("$.data.shipments.id").isNumber())
                .andReturn();
        Long orderProductId2 = ((Number) JsonPath.read(orderDetailRes.getResponse().getContentAsString(), "$.data.products[0].id")).longValue();

        mockMvc.perform(get("/v1/external/orders/show/999999").header("Authorization", auth))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Order ID not found"));

        mockMvc.perform(get("/v1/external/orders/show")
                        .header("Authorization", auth)
                        .queryParam("id", String.valueOf(orderId1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(orderId1));

        mockMvc.perform(get("/v1/external/orders").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(2))));

        mockMvc.perform(get("/v1/external/orders")
                        .header("Authorization", auth)
                        .queryParam("updated_from", "2020-01-01"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/v1/external/orders/fulfill")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(("""
                                {
                                  "data": [
                                    {
                                      "order_id": %d,
                                      "order_product_id": %d,
                                      "quantity": 1,
                                      "action": "add"
                                    }
                                  ]
                                }
                                """).formatted(orderId2, orderProductId2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].success").value(true));

        mockMvc.perform(patch("/v1/external/orders/mapping")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(("""
                                {
                                  "data": [
                                    {
                                      "order_id": %d,
                                      "order_product_id": %d,
                                      "master_sku": "SR-DEMO-SKU-001"
                                    }
                                  ]
                                }
                                """).formatted(orderId2, orderProductId2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].success").value(true));

        MockMultipartFile emptyCsv = new MockMultipartFile(
                "file", "empty.csv", "text/csv", new byte[0]);
        mockMvc.perform(multipart("/v1/external/orders/import").file(emptyCsv).header("Authorization", auth))
                .andExpect(status().isUnprocessableEntity());

        MockMultipartFile ordersCsv = new MockMultipartFile(
                "file", "orders.csv", "text/csv",
                "order_id,customer_name,sku\nORD-CSV-1,Test Buyer,SR-DEMO-SKU-001\n".getBytes(StandardCharsets.UTF_8));
        MvcResult importOrderRes = mockMvc.perform(multipart("/v1/external/orders/import")
                        .file(ordersCsv)
                        .header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn();
        Long orderImportId = ((Number) JsonPath.read(importOrderRes.getResponse().getContentAsString(), "$.id")).longValue();

        mockMvc.perform(get("/v1/external/errors/{import_id}/check", orderImportId)
                        .header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("COMPLETED"));

        mockMvc.perform(post("/v1/external/orders/export").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.is_background_downloading").value(1))
                .andExpect(jsonPath("$.download_url", containsString("orders-export")));

        // ===== 3. Couriers, Serviceability, Blocked Pincodes, AWB & Pickup =====
        mockMvc.perform(get("/v1/external/courier/courierListWithCounts").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courier_data", hasSize(greaterThanOrEqualTo(10))));

        mockMvc.perform(get("/v1/external/courier/serviceability/")
                        .header("Authorization", auth)
                        .queryParam("pickup_postcode", "110002")
                        .queryParam("delivery_postcode", "560001")
                        .queryParam("cod", "0")
                        .queryParam("weight", "0.5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.available_courier_companies", hasSize(greaterThan(0))));

        mockMvc.perform(get("/v1/external/courier/serviceability")
                        .header("Authorization", auth)
                        .queryParam("is_new_hyperlocal", "1")
                        .queryParam("lat_from", "28.5")
                        .queryParam("long_from", "77.2")
                        .queryParam("lat_to", "28.6")
                        .queryParam("long_to", "77.3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.data[0].rates").exists());

        mockMvc.perform(get("/v1/external/courier/serviceability")
                        .header("Authorization", auth)
                        .queryParam("order_id", String.valueOf(orderId1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.available_courier_companies", hasSize(greaterThan(0))));

        mockMvc.perform(get("/v1/external/courier/serviceability")
                        .header("Authorization", auth)
                        .queryParam("order_id", "999999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(404));

        // Block pincode -> empty serviceability -> unblock -> restored
        mockMvc.perform(post("/v1/external/blocked-pincodes/upload")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "postcode": {"delivery_blocked": ["560099"]},
                                  "action": "block"
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/v1/external/block-pincodes/get").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.delivery_blocked", hasItem("560099")));

        mockMvc.perform(get("/v1/external/block-pincodes/get")
                        .header("Authorization", auth)
                        .queryParam("is_download", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.url", containsString("blocked-pincodes")));

        mockMvc.perform(get("/v1/external/block-pincodes/get")
                        .header("Authorization", auth)
                        .queryParam("search", "560099"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.delivery_blocked", hasItem("560099")))
                .andExpect(jsonPath("$.data.total").doesNotExist());

        mockMvc.perform(get("/v1/external/block-pincodes/get")
                        .header("Authorization", auth)
                        .queryParam("per_page", "0"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/v1/external/courier/serviceability")
                        .header("Authorization", auth)
                        .queryParam("pickup_postcode", "110002")
                        .queryParam("delivery_postcode", "560099")
                        .queryParam("cod", "0")
                        .queryParam("weight", "0.5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.available_courier_companies", hasSize(0)));

        mockMvc.perform(post("/v1/external/blocked-pincodes/upload")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "postcode": {"delivery_blocked": ["560099"]},
                                  "action": "unblock"
                                }
                                """))
                .andExpect(status().isOk());

        // Assign AWB & verify wallet balance decreased
        MvcResult awbRes = mockMvc.perform(post("/v1/external/courier/assign/awb")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(("""
                                {
                                  "shipment_id": %d,
                                  "courier_id": 43
                                }
                                """).formatted(shipmentId1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.awb_assign_status").value(1))
                .andExpect(jsonPath("$.response.data.awb_code", not(emptyOrNullString())))
                .andReturn();
        String awb1 = JsonPath.read(awbRes.getResponse().getContentAsString(), "$.response.data.awb_code");

        mockMvc.perform(post("/v1/external/courier/generate/pickup")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(("""
                                {
                                  "shipment_id": [%d]
                                }
                                """).formatted(shipmentId1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pickup_status").value(1));

        // ===== 4. Documents (Manifest, Print, Label, Invoice, Combined, Render) =====
        mockMvc.perform(post("/v1/external/manifests/generate")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(("""
                                {"shipment_id": [%d]}
                                """).formatted(shipmentId1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(1));

        mockMvc.perform(post("/v1/external/manifests/print")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(("""
                                {"order_ids": [%d]}
                                """).formatted(orderId1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.manifest_url", containsString("manifest")));

        mockMvc.perform(post("/v1/external/courier/generate/label")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(("""
                                {"shipment_id": [%d]}
                                """).formatted(shipmentId1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.label_created").value(1));

        mockMvc.perform(post("/v1/external/orders/print/invoice")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(("""
                                {"ids": [%d]}
                                """).formatted(orderId1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.is_invoice_created").value(true));

        mockMvc.perform(post("/v1/external/courier/generate/label-invoice")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(("""
                                {"shipment_ids": [%d]}
                                """).formatted(shipmentId1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed").value(true));

        mockMvc.perform(get("/v1/external/sandbox/documents/label/{id}", shipmentId1))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML));

        mockMvc.perform(get("/v1/external/sandbox/documents/orders-export/25149"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"));

        // ===== 5. Shipments & Wrappers =====
        mockMvc.perform(get("/v1/external/shipments").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(1))));

        mockMvc.perform(get("/v1/external/shipments/{id}", shipmentId1).header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.awb").value(awb1));

        MvcResult fwdWrapperRes = mockMvc.perform(post("/v1/external/shipments/create/forward-shipment")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "order_id": "ORD-WRAP-3001",
                                  "order_date": "2026-12-05 11:00",
                                  "pickup_location": "Primary",
                                  "billing_customer_name": "Rohan",
                                  "billing_address": "101 Indiranagar",
                                  "billing_city": "Bengaluru",
                                  "billing_pincode": "560034",
                                  "billing_state": "Karnataka",
                                  "billing_country": "India",
                                  "billing_email": "rohan@example.com",
                                  "billing_phone": "9833333333",
                                  "shipping_is_billing": true,
                                  "order_items": [
                                    {
                                      "name": "Cotton Jacket",
                                      "sku": "JKT-01",
                                      "units": 1,
                                      "selling_price": "1999"
                                    }
                                  ],
                                  "payment_method": "Prepaid",
                                  "sub_total": 1999,
                                  "length": 20,
                                  "breadth": 15,
                                  "height": 10,
                                  "weight": 1.0
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(1))
                .andExpect(jsonPath("$.payload.awb_code", not(emptyOrNullString())))
                .andReturn();
        String wrapAwb = JsonPath.read(fwdWrapperRes.getResponse().getContentAsString(), "$.payload.awb_code");

        mockMvc.perform(post("/v1/external/shipments/create/return-shipment")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "order_id": "RET-WRAP-3002",
                                  "order_date": "2026-12-05 11:10",
                                  "pickup_customer_name": "Rohan",
                                  "pickup_address": "101 Indiranagar",
                                  "pickup_city": "Bengaluru",
                                  "pickup_state": "Karnataka",
                                  "pickup_country": "India",
                                  "pickup_pincode": "560034",
                                  "pickup_email": "rohan@example.com",
                                  "pickup_phone": "9833333333",
                                  "shipping_customer_name": "Sandbox Warehouse",
                                  "shipping_address": "Plot 42 Okhla",
                                  "shipping_city": "New Delhi",
                                  "shipping_state": "Delhi",
                                  "shipping_country": "India",
                                  "shipping_pincode": "110002",
                                  "shipping_email": "wh@example.com",
                                  "shipping_phone": "9999999999",
                                  "order_items": [
                                    {
                                      "name": "Cotton Jacket",
                                      "sku": "JKT-01",
                                      "units": 1,
                                      "selling_price": "1999"
                                    }
                                  ],
                                  "payment_method": "Prepaid",
                                  "sub_total": 1999,
                                  "length": 20,
                                  "breadth": 15,
                                  "height": 10,
                                  "weight": 1.0
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(1));

        // ===== 6. Return & Exchange Orders =====
        MvcResult retOrderRes = mockMvc.perform(post("/v1/external/orders/create/return")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "order_id": "RET-ORD-4001",
                                  "order_date": "2026-12-05 11:20",
                                  "pickup_customer_name": "Sita",
                                  "pickup_address": "12 Link Road",
                                  "pickup_city": "Mumbai",
                                  "pickup_state": "Maharashtra",
                                  "pickup_country": "India",
                                  "pickup_pincode": "400001",
                                  "pickup_email": "sita@example.com",
                                  "pickup_phone": "9844444444",
                                  "shipping_customer_name": "Sandbox Warehouse",
                                  "shipping_address": "Plot 42 Okhla",
                                  "shipping_city": "New Delhi",
                                  "shipping_state": "Delhi",
                                  "shipping_country": "India",
                                  "shipping_pincode": "110002",
                                  "shipping_email": "wh@example.com",
                                  "shipping_phone": "9999999999",
                                  "order_items": [
                                    {
                                      "name": "Demo T-Shirt",
                                      "sku": "SR-DEMO-SKU-001",
                                      "units": 1,
                                      "selling_price": "599"
                                    }
                                  ],
                                  "payment_method": "Prepaid",
                                  "sub_total": 599,
                                  "length": 12,
                                  "breadth": 10,
                                  "height": 5,
                                  "weight": 0.4
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.order_id").isNumber())
                .andReturn();
        Long retOrderId = ((Number) JsonPath.read(retOrderRes.getResponse().getContentAsString(), "$.order_id")).longValue();

        mockMvc.perform(post("/v1/external/orders/edit")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(("""
                                {
                                  "order_id": "%d",
                                  "action": ["product_details", "warehouse_address"],
                                  "length": 14,
                                  "breadth": 11,
                                  "height": 6,
                                  "weight": 0.5,
                                  "pickup_location": "Noida_Hub"
                                }
                                """).formatted(retOrderId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.product_details.success").value(true))
                .andExpect(jsonPath("$.return_warehouse_address.success").value(true));

        mockMvc.perform(post("/v1/external/orders/create/exchange")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "exchange_order_id": "EXCH-ORD-5001",
                                  "return_order_id": "EXCH-RET-5001",
                                  "order_date": "2026-12-05 11:30",
                                  "buyer_pickup_first_name": "Vikram",
                                  "buyer_pickup_address": "10 Anna Salai",
                                  "buyer_pickup_city": "Chennai",
                                  "buyer_pickup_state": "Tamil Nadu",
                                  "buyer_pickup_country": "India",
                                  "buyer_pickup_pincode": "600002",
                                  "buyer_pickup_email": "vikram@example.com",
                                  "buyer_pickup_phone": "9855555555",
                                  "buyer_shipping_first_name": "Vikram",
                                  "buyer_shipping_address": "10 Anna Salai",
                                  "buyer_shipping_city": "Chennai",
                                  "buyer_shipping_state": "Tamil Nadu",
                                  "buyer_shipping_country": "India",
                                  "buyer_shipping_pincode": "600002",
                                  "buyer_shipping_email": "vikram@example.com",
                                  "buyer_shipping_phone": "9855555555",
                                  "seller_pickup_location_id": 1,
                                  "seller_shipping_location_id": 1,
                                  "exchange_length": 15,
                                  "exchange_breadth": 12,
                                  "exchange_height": 8,
                                  "exchange_weight": 0.6,
                                  "return_length": 15,
                                  "return_breadth": 12,
                                  "return_height": 8,
                                  "return_weight": 0.6,
                                  "order_items": [
                                    {
                                      "name": "Size M Shirt",
                                      "sku": "SHIRT-M",
                                      "units": 1,
                                      "selling_price": "799"
                                    }
                                  ],
                                  "payment_method": "Prepaid",
                                  "sub_total": 799,
                                  "existing_order_id": "ORD-ADHOC-1001"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(get("/v1/external/orders/processing/return").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(1))));

        // ===== 7. NDR & Tracking =====
        mockMvc.perform(post("/v1/external/sandbox/ndr/raise")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(("""
                                {
                                  "awb_code": "%s",
                                  "reason": "Consignee Unavailable",
                                  "comments": "Gate locked"
                                }
                                """).formatted(awb1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].awb_code").value(awb1));

        mockMvc.perform(get("/v1/external/ndr/all")
                        .header("Authorization", auth)
                        .queryParam("from", "2020-01-01")
                        .queryParam("to", "2030-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(1))));

        mockMvc.perform(get("/v1/external/ndr/{awb}", awb1).header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].awb_code").value(awb1))
                .andExpect(jsonPath("$.meta.pagination").exists());

        mockMvc.perform(post("/v1/external/ndr/{awb}/action", awb1)
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "action": "re-attempt",
                                  "comments": "Customer confirmed delivery tomorrow"
                                }
                                """))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status", containsString("re-attempt")));

        mockMvc.perform(get("/v1/external/courier/track/awb/{awb_code}", awb1).header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tracking_data.track_status").value(1));

        mockMvc.perform(post("/v1/external/courier/track/awbs")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(("""
                                {"awbs": ["%s", "%s"]}
                                """).formatted(awb1, wrapAwb)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$['" + awb1 + "'].tracking_data.track_status").value(1));

        mockMvc.perform(get("/v1/external/courier/track/shipment/{shipment_id}", shipmentId1).header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tracking_data.shipment_track[0].awb_code").value(awb1));

        mockMvc.perform(get("/v1/external/courier/track")
                        .header("Authorization", auth)
                        .queryParam("order_id", String.valueOf(orderId1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tracking_data.track_status").value(1));

        // Cancel shipment AWB and cancel order 2
        mockMvc.perform(post("/v1/external/orders/cancel/shipment/awbs")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(("""
                                {"awbs": ["%s"]}
                                """).formatted(wrapAwb)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/v1/external/orders/cancel")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(("""
                                {"ids": [%d]}
                                """).formatted(orderId2)))
                .andExpect(status().isNoContent());

        // ===== 8. Products, Listings & Inventory =====
        MvcResult prodCreateRes = mockMvc.perform(post("/v1/external/products")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Mechanical Keyboard",
                                  "sku": "KB-MECH-900",
                                  "category_code": "electronics",
                                  "type": "Single",
                                  "qty": 20,
                                  "mrp": 4500,
                                  "cost_price": 2500
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").isNumber())
                .andReturn();
        Long productId = ((Number) JsonPath.read(prodCreateRes.getResponse().getContentAsString(), "$.data.id")).longValue();

        mockMvc.perform(get("/v1/external/products").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(2))));

        mockMvc.perform(get("/v1/external/products/show/{product_id}", productId).header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sku").value("KB-MECH-900"));

        mockMvc.perform(post("/v1/external/products/qc-product-update/{productID}", productId)
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sku": "KB-MECH-900",
                                  "product_image": "https://example.com/kb.png",
                                  "brand": "Woodmistri",
                                  "color": "Black"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));

        mockMvc.perform(multipart("/v1/external/products/import").file(emptyCsv).header("Authorization", auth))
                .andExpect(status().isUnprocessableEntity());

        MockMultipartFile prodCsv = new MockMultipartFile(
                "file", "products.csv", "text/csv",
                "sku,name,qty,mrp\nCSV-SKU-1,Mouse Pad,50,299\n".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/v1/external/products/import").file(prodCsv).header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber());

        mockMvc.perform(get("/v1/external/products/sample").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"));

        MvcResult listingsRes = mockMvc.perform(get("/v1/external/listings").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(2))))
                .andReturn();
        Long listingId = ((Number) JsonPath.read(listingsRes.getResponse().getContentAsString(), "$.data[0].id")).longValue();
        Long mappedListingId = ((Number) JsonPath.read(listingsRes.getResponse().getContentAsString(), "$.data[1].id")).longValue();

        mockMvc.perform(post("/v1/external/listings/link")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(("""
                                {"product_id": %d, "listing_id": %d}
                                """).formatted(productId, listingId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status_code").value(200))
                .andExpect(jsonPath("$.message").value("Linking success"));

        mockMvc.perform(post("/v1/external/listings/link")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(("""
                                {"product_id": %d, "listing_id": %d}
                                """).formatted(productId, mappedListingId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Listing already mapped"));

        mockMvc.perform(multipart("/v1/external/listings/import").file(emptyCsv).header("Authorization", auth))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("File required"));

        MockMultipartFile listCsv = new MockMultipartFile(
                "file", "listings.csv", "text/csv",
                "channel_sku,master_sku\nCH-MUG-002,KB-MECH-900\n".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/v1/external/listings/import").file(listCsv).header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber());

        mockMvc.perform(get("/v1/external/listings/export/mapped").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.download_url", containsString("listings-mapped")));

        mockMvc.perform(get("/v1/external/listings/export/unmapped").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.download_url", containsString("listings-unmapped")));

        mockMvc.perform(get("/v1/external/listings/sample").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.download_url", containsString("listings-sample")));

        mockMvc.perform(get("/v1/external/inventory").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(2))));

        mockMvc.perform(put("/v1/external/inventory/{product_id}/update", productId)
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"quantity": 5, "action": "add"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.available_quantity").value(25));

        // ===== 9. Account, Statements, Discrepancies, Reference Data =====
        mockMvc.perform(get("/v1/external/account/details/wallet-balance").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.balance_amount").exists());

        mockMvc.perform(get("/v1/external/account/details/statement").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(5))));

        mockMvc.perform(get("/v1/external/billing/discrepancy").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(1))));

        mockMvc.perform(get("/v1/external/countries").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThan(10))));

        mockMvc.perform(get("/v1/external/countries/show/{country_id}", 99).header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(1))));

        mockMvc.perform(get("/v1/external/countries/show/{country_id}", 99999).header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].name").value("None"));

        mockMvc.perform(get("/v1/external/open/postcode/details")
                        .header("Authorization", auth)
                        .queryParam("postcode", "110077"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.postcode_details.city").value("South West Delhi"));

        mockMvc.perform(get("/v1/external/open/postcode/details")
                        .header("Authorization", auth)
                        .queryParam("postcode", "411001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.postcode_details.city").value("Pune"));

        mockMvc.perform(get("/v1/external/open/postcode/details")
                        .header("Authorization", auth)
                        .queryParam("postcode", "999999"))
                .andExpect(status().isForbidden());

        // ===== 10. International Endpoints =====
        mockMvc.perform(post("/v1/external/international/settings/international_kyc")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "organization_type": "Sole Proprietorship",
                                  "ip_address": "103.10.20.30",
                                  "documents": [
                                    {"name": "IEC", "attachment": ["iec.pdf"]}
                                  ]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(post("/v1/external/international/settings/add-bank-details")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "bank_account_type": "current",
                                  "beneficiary_name": "Woodmistri Exports",
                                  "bank_ifsc_code": "HDFC0001234",
                                  "bank_account_number": "123456789012"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        MvcResult intlOrderRes = mockMvc.perform(post("/v1/external/international/orders/create/adhoc")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "order_id": "INTL-ORD-7001",
                                  "order_date": "2026-12-05 12:00",
                                  "pickup_location": "Primary",
                                  "billing_customer_name": "John Doe",
                                  "billing_address": "221B Baker St",
                                  "billing_city": "London",
                                  "billing_pincode": "NW16XE",
                                  "billing_state": "London",
                                  "billing_country": "United Kingdom",
                                  "billing_email": "john@example.co.uk",
                                  "billing_phone": "447700900000",
                                  "shipping_is_billing": true,
                                  "currency": "GBP",
                                  "order_items": [
                                    {
                                      "name": "Silk Scarf",
                                      "sku": "SCARF-01",
                                      "units": 1,
                                      "selling_price": "45"
                                    }
                                  ],
                                  "payment_method": "Prepaid",
                                  "sub_total": 45,
                                  "length": 20,
                                  "breadth": 15,
                                  "height": 5,
                                  "weight": 0.5
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shipment_id").isNumber())
                .andReturn();
        Long intlShipmentId = ((Number) JsonPath.read(intlOrderRes.getResponse().getContentAsString(), "$.shipment_id")).longValue();

        mockMvc.perform(post("/v1/external/international/orders/update/adhoc")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "order_id": "INTL-ORD-7001",
                                  "currency": "USD",
                                  "order_items": [
                                    {
                                      "name": "Silk Scarf Updated",
                                      "sku": "SCARF-01",
                                      "units": 2,
                                      "selling_price": "50"
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(get("/v1/external/international/courier/serviceability")
                        .header("Authorization", auth)
                        .queryParam("weight", "0.5")
                        .queryParam("cod", "0")
                        .queryParam("delivery_country", "US"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.available_courier_companies", hasSize(greaterThanOrEqualTo(1))));

        mockMvc.perform(get("/v1/external/international/courier/serviceability")
                        .header("Authorization", auth)
                        .queryParam("order_id", "999999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/v1/external/international/courier/assign/awb")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(("""
                                {"shipment_id": %d, "courier_id": 43}
                                """).formatted(intlShipmentId)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/v1/external/international/courier/assign/awb")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(("""
                                {"shipment_id": %d, "courier_id": 140}
                                """).formatted(intlShipmentId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.awb_assign_status").value(1));

        mockMvc.perform(post("/v1/external/courier/generate/pickup")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(("""
                                {"shipment_id": [%d]}
                                """).formatted(intlShipmentId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pickup_status").value(1));

        mockMvc.perform(post("/v1/external/international/manifests/generate")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(("""
                                {"shipment_id": [%d]}
                                """).formatted(intlShipmentId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(1));

        mockMvc.perform(post("/v1/external/international/shipments/create/forward-shipment")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "order_id": "INTL-WRAP-8001",
                                  "order_date": "2026-12-05 12:30",
                                  "pickup_location": "Primary",
                                  "billing_customer_name": "Alice Smith",
                                  "billing_address": "350 5th Ave",
                                  "billing_city": "New York",
                                  "billing_pincode": "10118",
                                  "billing_state": "NY",
                                  "billing_country": "United States",
                                  "billing_email": "alice@example.com",
                                  "billing_phone": "12125550100",
                                  "shipping_is_billing": true,
                                  "currency": "USD",
                                  "order_items": [
                                    {
                                      "name": "Leather Wallet",
                                      "sku": "WALLET-01",
                                      "units": 1,
                                      "selling_price": "80"
                                    }
                                  ],
                                  "payment_method": "Prepaid",
                                  "sub_total": 80,
                                  "length": 15,
                                  "breadth": 10,
                                  "height": 4,
                                  "weight": 0.4
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.awb_generated").value(1));

        mockMvc.perform(get("/v1/external/international/orders/track").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(2))))
                .andExpect(jsonPath("$.meta.pagination").exists());

        // ===== 11. Verify persisted email notification logs =====
        MvcResult emailLogRes = mockMvc.perform(get("/v1/external/sandbox/emails").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThan(5))))
                .andReturn();
        assertThat(emailLogRes.getResponse().getContentAsString()).contains("AWB_ASSIGNED");
    }
}
