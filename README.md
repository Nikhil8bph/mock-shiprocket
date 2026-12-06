This repository provides a local and cloud-ready testing sandbox that mocks Shiprocket API behavior (`https://apidocs.shiprocket.in/`). It is for development and testing purposes only and does not claim to be, replace, or serve as an alternative to Shiprocket or its services. For official product information, service requirements, and support, visit [Shiprocket](https://www.shiprocket.in/).

## License
This project is intended for sandbox development and integration testing. Contact [nikhil8.jsg@gmail.com](mailto:nikhil8.jsg@gmail.com) for any inquiries.

Point the application under test at `http://localhost:8080/v1/external` and authenticate via `POST /v1/external/auth/login` to obtain a Bearer token (`Authorization: Bearer <token>` or `?token=<token>`). All shipment lifecycle events (order creation, AWB assignment, pickup scheduling, manifest/label/invoice generation, cancellations, NDR actions, and exports) persist to MySQL and dispatch notification emails via Gmail SMTP to the configured sandbox inbox, while recording an audit trail in `sr_email_notifications`.

## Run locally
Use Java 21 or newer. Copy [`.env.example`](.env.example) to `.env`, fill in the required database and Gmail SMTP credentials, and keep `.env` private (Git ignores it).

| Variable | Value |
| --- | --- |
| `DB_HOST` | MySQL host, for example `db.example.com`. |
| `DB_PORT` | MySQL port, for example `3306`. |
| `DB_NAME` | Database name (for example `shiprocket_sandbox`). |
| `DB_USER` | MySQL username. |
| `DB_PASSWORD` | Password for the MySQL user. |
| `MAIL_FROM` | Gmail or Google Workspace address used as the sender (`spring.mail.username` fallback). |
| `MAIL_TO` | Inbox that receives all sandbox notification emails. |
| `MAIL_USERNAME` | Gmail SMTP username (usually the same as `MAIL_FROM`). |
| `MAIL_PASSWORD` | Google App Password without display spaces. [Google app password setup](https://support.google.com/accounts/answer/185833) |
| `SANDBOX_API_PASSWORD` | Password for the seeded default API user (`sandbox.auth.default-user-password`). |

Optional settings include `PORT` (defaults to `8080`), `DB_URL` / `SPRING_DATASOURCE_URL`, `MAIL_ENABLED` (defaults to `true`), `SANDBOX_BASE_URL` (defaults to `RENDER_EXTERNAL_URL` or `http://localhost:8080`), `SANDBOX_API_EMAIL`, `SANDBOX_COMPANY_ID`, `SANDBOX_COMPANY_NAME`, and `TOKEN_TTL_HOURS`.

Flyway creates the schema tables, seeds reference couriers/countries/zones/postcodes, and `SandboxDataInitializer` populates realistic, idempotent sandbox operational data on startup. The database user needs schema creation and read/write permissions.

To start the sandbox server from PowerShell, load the environment variables and run Maven:

```powershell
.\mvnw.cmd spring-boot:run
```

The server includes an interactive OpenAPI definition. Open Swagger UI at [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html). Call `POST /v1/external/auth/login` first, copy the returned `token`, click **Authorize**, and enter the Bearer token. The OpenAPI JSON is available at `/v3/api-docs`.

Authenticate, create an adhoc order, and fetch orders using the same contract as Shiprocket:

```powershell
$login = @{ email = $env:SANDBOX_API_EMAIL; password = $env:SANDBOX_API_PASSWORD } | ConvertTo-Json -Compress
$authRes = $login | curl.exe --silent --header "Content-Type: application/json" --data-binary '@-' "http://localhost:8080/v1/external/auth/login" | ConvertFrom-Json
$token = $authRes.token

curl.exe --header "Authorization: Bearer $token" "http://localhost:8080/v1/external/orders"
curl.exe --header "Authorization: Bearer $token" "http://localhost:8080/v1/external/courier/serviceability?pickup_postcode=110002&delivery_postcode=560001&cod=0&weight=0.5"
```

## Run with Docker
Build the image from the project root. Swagger UI and Flyway migrations are bundled.

```powershell
docker build -t shiprocket-mock .
docker run --rm --env-file .env -e PORT=8080 -p 127.0.0.1:8080:8080 shiprocket-mock
```

Docker reads `.env` at runtime using plain `KEY=value` lines. The image sets `SERVER_ADDRESS` to `0.0.0.0` and runs as non-root user `10001:1000`. The container connects to the configured MySQL database and Gmail SMTP server.

## Deploy on Render
Copy [`render.example.yml`](render.example.yml) to `render.yml` (which is ignored by Git) or `render.yaml` for your private Render Blueprint configuration, and push the project to a Git repository connected to Render. In the Render Dashboard, create a **Blueprint** using that configuration file. It creates a Docker web service, binds the server to `0.0.0.0` on Render's `PORT`, and uses `/actuator/health` to verify that the application and MySQL connection are healthy. [Render Blueprint setup](https://render.com/docs/infrastructure-as-code)

Enter `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `MAIL_FROM`, `MAIL_TO`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `SANDBOX_API_PASSWORD`, and optionally `SANDBOX_BASE_URL` when Render prompts (or configure them under **Environment**). Render injects them at runtime. [Render environment variables](https://render.com/docs/configure-environment-variables)

The Blueprint uses the paid `0.5c-512mb` plan because free Render web services block outbound SMTP on port 587. If your MySQL server restricts inbound IPs, allow the outbound CIDR ranges listed under **Connect -> Outbound** on your Render service. [SMTP restrictions](https://render.com/docs/free) · [Render outbound IPs](https://render.com/docs/outbound-ip-addresses)

After deployment, point your client base URL to the Render HTTPS URL (e.g. `https://<service>.onrender.com/v1/external`). Generated label, manifest, invoice, and export URLs automatically use `RENDER_EXTERNAL_URL` unless overridden by `SANDBOX_BASE_URL`. [Render default environment variables](https://render.com/docs/environment-variables)

## Sandbox behavior & seeded data
- **Default API Account**: Configured via `SANDBOX_API_EMAIL` (default `sandbox@shiprocket.local`) and `SANDBOX_API_PASSWORD` (Company ID `25149`, `"Woodmistri Sandbox"`). Tokens expire after `TOKEN_TTL_HOURS` (default `240` hours) and can be revoked via `POST /v1/external/auth/logout`.
- **Channels & Pickup Hubs**: Pre-seeded with 3 active channels (`CUSTOM`, `Woodmistri Shopify Store`, `Woodmistri WooCommerce`) and 3 warehouses (`Primary` New Delhi `110002`, `Mumbai_West_Hub` `400001`, `Bengaluru_South_Hub` `560034`).
- **Catalog & Listings**: Pre-seeded with 5 SKUs (`SR-DEMO-SKU-001`, `WM-MUG-002`, `WM-HEADSET-003`, `WM-WALLET-004`, and combo SKU `WM-COMBO-GIFT-005`) plus 4 channel listings (including 1 unmapped SKU ready for `/v1/external/listings/link`).
- **Orders, Shipments, Tracking & NDR**: Pre-seeded with 6 relationally linked orders covering all lifecycle states — `DELIVERED` (`SEED-ORD-1001`), `OUT FOR DELIVERY` with active NDR (`SEED-ORD-1002` / AWB `19040000000001`), `PICKUP SCHEDULED` (`SEED-ORD-1003`), `NEW` unassigned (`SEED-ORD-1004`), `RETURN PENDING` (`SEED-RET-2001`), and `IN TRANSIT` international US export (`SEED-INTL-3001`).
- **Couriers & Reference Data**: Pre-seeded with 12 domestic, surface, air, document, reverse, hyperlocal, and international couriers, 39 countries with state zones, 18 major Indian postcode localities, and 2 sample blocked pincodes (`799001`, `194103`).
- **Wallet & Billing**: Starts with ₹10,000.00 wallet balance, a balanced statement ledger matching the seeded shipments, and 1 sample open weight discrepancy.
- **Email Audit Logs**: Inspect all persisted Gmail SMTP notifications via `GET /v1/external/sandbox/emails`.

Run the full integration and unit test suite locally with `.\mvnw.cmd test` (uses H2 in MySQL mode and mocks SMTP delivery).
