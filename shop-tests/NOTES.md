# Lab-06 notes

Fill this file in while you work. The grader reads it.

## Bugs found in `src/main` (Tasks 1 to 5)

Do not fix them yet: write down the class, what you expected and what happened. The challenge is where you fix bugs.

-

## Task 3: the strict-stubs failure

Paste the `UnnecessaryStubbingException` message here, then say how you fixed the test.

```text
org.mockito.exceptions.misusing.UnnecessaryStubbingException:

Unnecessary stubbings detected.
Clean & maintainable test code requires zero unnecessary code.
Following stubbings are unnecessary (click to navigate to relevant line of code):
  1. -> at edu.itc.shop.service.ProductServiceTest.reportsMissingProductById(ProductServiceTest.java:91)
```

## Task 4: how long do the tests take?

| Test class | Kind | Time |
|------------|------|------|
| MoneyTest | unit | |
| ProductControllerTest | web slice | |
| ProductRepositoryTest | JPA slice | |
| JwtFilterTest | web slice with security | |

## Task 5: coverage

Line coverage of the whole project: ... %

The three classes with the lowest coverage:

1.
2.
3.

## Other observations

-

## Task 3 — Mockito

- `ProductRepository` and `PriceClient` are mocked so the tests control database and price API responses. A real `ProductService` runs the logic under test.
- A fixed `Clock` gives product creation a predictable timestamp. An `ArgumentCaptor` exposes the product passed to `save` so the test can check its SKU, price, and timestamp. `InOrder` verifies that the price lookup precedes the save.
- Negative verification checks that a failed price lookup never triggers a save and that an invalid restock performs only a repository lookup and never calls the price client.
- The `MoneyFormatter` spy uses the real German currency formatter for 49.90 and returns a stubbed `n/a` for zero. The test verifies two calls to `format`.
- Running `ProductServiceTest#reportsMissingProductById` by itself with a temporary price stub produced the strict-stubbing error shown above. The test exercises a repository lookup, so the price stub was unused. Removing it let the test pass with strict stubbing enabled.



## Task 4: Slice testing and performance comparison

| Test class | Tests | Failures | Errors | Time |
|---|---:|---:|---:|---:|
| ProductControllerTest | 5 | 0 | 0 | 0.077 s |
| ProductRepositoryTest | 3 | 0 | 0 | 1.533 s |
| ProductQueryTest | 1 | 0 | 0 | 0.042 s |
| JwtFilterTest | 3 | 0 | 0 | 0.443 s |
| Total | 12 | 0 | 0 | 2.095 s |

### Performance comparison with Task 1

The IdGeneratorTest unit tests completed 200 executions in 0.067 seconds, while the 12 slice tests completed in 2.095 seconds.

Slice tests take longer because they initialize parts of the Spring application context, configure Spring Security, and use an embedded H2 database for repository testing. Unit tests execute directly without these additional components.

A complete Task 1 timing comparison could not be established because MoneyTest reported zero executed tests.

### Test results

- Controller tests verified HTTP 200, 400, 401, 403 and 404 responses.
- Repository tests verified derived queries and the unique SKU constraint.
- SQL fixture testing verified the price-based count query.
- JWT filter tests verified missing, valid and expired tokens.
- All 12 Task 4 tests passed after integrating Tasks 1–3.
- No production code was modified.


### Task 5 — JaCoCo Coverage Analysis

The complete Lab-06 test suite achieved **82.9% line coverage**, satisfying the required 80% coverage threshold.

The three least-covered classes are:

1. **ProductPageController** — 33.3% line coverage. The product page functionality needs additional test coverage.
2. **ProductService** — 68.2% line coverage. Some service logic and branches remain untested.
3. **ApiExceptionHandler** — 75.0% line coverage. Some exception-handling paths remain untested.

JaCoCo's coverage gate passed, and the GitHub Actions CI workflow completed successfully.