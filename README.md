# SeleniumFinalProject-2
Products and search tests for the Automation Exercise project

- **Member:** Mohamed Rafat
- **Feature:** Products, Search & Review on [Automation Exercise](https://automationexercise.com/)
- **Branch:** `feature/mohamed-rafat-products`
- **Test class:** `src/test/java/com/bua/automation/ProductsTests.java`
- **Stack:** Java 17, Maven, JUnit 5, Selenium WebDriver, Google Chrome

## Test cases

| ID | Test method | Type | Data | Expected result |
|---|---|---|---|---|
| TC-PRD-01 | `viewProductDetails` | Positive | Product 1 | Details page shows Blue Top, category, price Rs. 500 and availability |
| TC-PRD-02 | `searchExistingProduct` | Positive, EP | `Blue Top` | Only Blue Top is listed |
| TC-PRD-03 | `searchMissingProduct` | Negative, EP | `zzzznotaproduct123` | No products are listed |
| TC-PRD-04 | `reviewWithEmptyEmail` | Negative, BVA (length 0) | Empty review email | Browser validation blocks the review |
| TC-PRD-05 | `searchOneCharacter` | Positive, EP | `a` | Some products are listed, but not the full catalog |
| TC-PRD-06 | `searchIgnoresLetterCase` | Positive, EP | `bLUE tOP` | Only Blue Top is listed |
| TC-PRD-07 | `searchEmptyKeyword` | EP | Empty search | The full catalog stays listed |
| TC-PRD-08 | `reviewWithValidData` | Positive, EP | Valid name, email and review | "Thank you for your review." is shown |

BVA for search length is not applicable: the site shows no minimum or maximum length for the search field.

## Run the tests

```bash
mvn test
```

In Eclipse: right-click `ProductsTests.java`, then `Run As -> JUnit Test`.

## Notes

- The tests use the live website, so they need an internet connection and can fail if its products change.
- TC-PRD-01 clicks "View Product". If a Google full-page ad holds the click, the test opens the product page directly.
- Google ads can add words to product names, so product lists are compared by product ID.
- The site confirms a review in the browser only. TC-PRD-08 checks the message, not that the review is stored.
