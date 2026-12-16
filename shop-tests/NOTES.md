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
