# shop-tests

A small Spring Boot shop application for **Lab 06: Testing in Java Web Applications (JUnit, Mockito)**. This branch contains the unit testing work for Tasks 1–3.

> CI status pending. A successful GitHub Actions run has yet to be verified.

## What you need

| Tool | Requirement |
|------|-------------|
| JDK | 25. Check with `java -version`. |
| Maven | The included Maven Wrapper manages Maven. |
| Git | Use Git to obtain the project checkout. |

The current unit tests and the development profile run without Docker.

## First steps

From the Git checkout, open the `shop-tests` directory. On macOS or Linux, run `chmod +x mvnw` if the wrapper is missing its executable permission.

Use the Maven Wrapper to start the application at <http://localhost:8080>.

- On macOS or Linux, run `./mvnw spring-boot:run`.
- In Windows PowerShell, run `.\mvnw.cmd spring-boot:run`.

## Try the application

`./mvnw spring-boot:run` starts the **dev** profile. It needs no database and no other server:

- the data is in an in-memory H2 database and is gone when you stop the application;
- three demo products exist: `KB-01`, `MS-01`, `CB-01`;
- the application answers its own price requests (every new product costs 49.90);
- the log shows two demo tokens, one for the user `alice` and one for the administrator `admin`.

Every URL under `/api` needs a token. Copy one from the log:

```text
Demo token, user alice (ROLE_USER):  eyJhbGciOiJIUzI1NiJ9...
Demo token, user admin (ROLE_ADMIN): eyJhbGciOiJIUzI1NiJ9...
```

```bash
TOKEN=eyJhbGciOiJIUzI1NiJ9...        # paste the whole token

curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/products
curl -H "Authorization: Bearer $TOKEN" "http://localhost:8080/api/products?q=key"
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/products/1

# these two need the admin token
curl -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
     -d '{"sku":"HS-01","name":"Headset"}' http://localhost:8080/api/products
curl -X PATCH -H "Authorization: Bearer $TOKEN" "http://localhost:8080/api/products/1/stock?delta=-2"
```

The product page needs no token: <http://localhost:8080/products/KB-01>

## The REST API

| Request | Who | Answer |
|---------|-----|--------|
| `GET /api/products` | any user | `200`, all products |
| `GET /api/products?q=key` | any user | `200`, products whose name contains `key` |
| `GET /api/products/{id}` | any user | `200`, or `404` |
| `POST /api/products` with `{"sku": "...", "name": "..."}` | ADMIN | `201` and a `Location` header, or `400`, `409` (SKU exists), `503` (no price) |
| `PATCH /api/products/{id}/stock?delta=-2` | ADMIN | `200`, or `404`, `409` (not enough stock) |
| `GET /products/{sku}` | everybody | the HTML product page, or `404` |

A product looks like this:

```json
{"id": 1, "sku": "KB-01", "name": "Mechanical Keyboard", "priceCents": 4990, "stock": 5}
```

Every error is a problem detail (`application/problem+json`):

```json
{"status": 404, "title": "Not Found", "detail": "Product 999 not found", "instance": "/api/products/999"}
```

Without a token the answer is `401`; with a token that lacks the role ADMIN, `POST` and `PATCH` answer `403`.

## The code

Read it before you test it. Every class is small, and its Javadoc states the rules it must follow.

```text
edu.itc.shop
├── ShopApplication            starts the application; the beans Clock, TaxTable, MoneyFormatter; the dev profile
├── domain/      Money, Percent, Product (JPA entity, table "product"), OrderStatus
├── service/     PricingService, TaxTable, PriceLine      VAT and discounts
│                IdGenerator                              order numbers
│                PriceClient                              calls the external price API
│                ProductService                           create, get, search, restock
│                ProductNotFoundException, InsufficientStockException, PriceUnavailableException
├── repository/  ProductRepository                        Spring Data JPA
├── web/         ProductController (/api/products), ApiExceptionHandler, dto/ ProductDto, CreateProduct
│                ProductPageController (/products/{sku})  the public product page
├── security/    SecurityConfig, JwtFilter, JwtService, JwtClaims
└── util/        MoneyFormatter
```

`JwtException` is the class of the JWT library: `io.jsonwebtoken.JwtException`.

## Settings

| Property | Meaning | Where the value comes from |
|----------|---------|----------------------------|
| `spring.datasource.*` | the database: PostgreSQL in production | environment `SHOP_DB_URL`, `SHOP_DB_USER`, `SHOP_DB_PASSWORD` |
| `shop.jwt.secret` | signs the tokens, at least 32 bytes | environment `SHOP_JWT_SECRET` |
| `shop.jwt.ttl` | how long a token is valid | `1h` |
| `shop.price-api.base-url` | the external price API | environment `SHOP_PRICE_API_URL` |

- `src/main/resources/application.yml` holds the real settings and no secret.
- `src/main/resources/application-dev.yml` is the dev profile of `./mvnw spring-boot:run`.
- `src/test/resources/application-test.yml` contains the test profile settings.

## Running the unit tests

Run the suite from the `shop-tests` directory.

**macOS/Linux**

```bash
./mvnw test
```

**Windows PowerShell**

```powershell
.\mvnw.cmd test
```

To run one class, add `-Dtest=MoneyTest`. Quote it as `'-Dtest=MoneyTest'` in PowerShell.

| Task | Completed test coverage |
|------|-------------------------|
| 1 | JUnit unit tests for `Money` and `PricingService`, including rounding, currency validation, and VAT calculations. |
| 2 | Parameterized tests for pricing and domain rules, plus repeated tests for order ID format and uniqueness. |
| 3 | Mockito unit tests for `ProductService`, reusable fixtures provided by `ProductBuilder` and the `Products` Object Mother, and a `MoneyFormatter` spy test. |

## Pending work

Task 4 slice tests and Task 5 integration tests, Testcontainers setup and execution, JaCoCo coverage, and GitHub Actions CI are pending. The POM declares Testcontainers dependencies for future integration tests.


## Lab-06 — Task 5: Integration Testing and CI

### Test Results

- Full-stack API integration tests: Passed
- PostgreSQL Testcontainers integration tests: Passed
- External Price API tests: Passed
- JaCoCo line coverage: **82.9%**
- Required coverage threshold: **80%**
- GitHub Actions CI: Passed

### Continuous Integration

GitHub Actions automatically runs the Maven verification process on pushes and pull requests.

**Successful CI run:** [Lab-06 Task 5 — GitHub Actions](https://github.com/ratanakpanhasay/lab02-Spring-Framework-group05/actions/runs/49807485510)

### Running the Tests

```bash
# Unit and slice tests
mvn test

# Unit tests, integration tests and coverage verification
mvn clean verify
```

PostgreSQL integration tests require Docker. If Docker is unavailable, Testcontainers skips the PostgreSQL tests.