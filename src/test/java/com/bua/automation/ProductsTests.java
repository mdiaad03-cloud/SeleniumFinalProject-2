package com.bua.automation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Automated UI tests for Products, Search & Review on Automation Exercise.
 * Assigned Member: Mohamed Rafat
 * Branch: feature/mohamed-rafat-products
 */
public class ProductsTests {
	static final String PRODUCTS_URL = "https://automationexercise.com/products";
	static final String PRODUCT_URL = "https://automationexercise.com/product_details/1";

	WebDriver driver;
	WebDriverWait wait;

	@BeforeEach
	void setUp() {
		driver = new ChromeDriver();
		driver.manage().window().maximize();
		wait = new WebDriverWait(driver, Duration.ofSeconds(15));
		driver.get(PRODUCTS_URL);
	}

	@AfterEach
	void tearDown() {
		if (driver != null)
			driver.quit();
	}

	/**
	 * TC-PRD-01 (Positive - Product Details):
	 * Click "View Product" for product 1 and verify its name, category, price and availability.
	 */
	@Test
	void viewProductDetails() {
		safeClick(wait.until(ExpectedConditions.elementToBeClickable(
				By.cssSelector("a[href='/product_details/1']"))));
		// The click either opens the product or is held by a Google ad (#google_vignette).
		wait.until(ExpectedConditions.or(
				ExpectedConditions.urlContains("/product_details/1"),
				ExpectedConditions.urlContains("google_vignette")));
		if (driver.getCurrentUrl().contains("google_vignette")) {
			driver.get(PRODUCT_URL);
		}

		WebElement details = wait.until(
				ExpectedConditions.visibilityOfElementLocated(By.className("product-information")));
		assertTrue(details.findElement(By.tagName("h2")).getText().contains("Blue Top"));
		assertTrue(details.getText().contains("Category:"));
		assertTrue(details.getText().contains("Rs. 500"));
		assertTrue(details.getText().contains("Availability:"));
		assertTrue(details.getText().contains("In Stock"));
	}

	/**
	 * TC-PRD-02 (Positive - EP Matching Keyword):
	 * Search for "Blue Top" and verify that only that product is listed.
	 */
	@Test
	void searchExistingProduct() {
		search("Blue Top");
		assertEquals("SEARCHED PRODUCTS", resultsHeading());
		assertEquals(List.of("1"), productIds());
		assertTrue(driver.findElement(By.cssSelector(".productinfo p")).getText().contains("Blue Top"));
	}

	/**
	 * TC-PRD-03 (Negative - EP Non-Matching Keyword):
	 * Search for a product that does not exist and verify that no product is listed.
	 */
	@Test
	void searchMissingProduct() {
		search("zzzznotaproduct123");
		assertEquals("SEARCHED PRODUCTS", resultsHeading());
		assertTrue(productIds().isEmpty());
	}

	/**
	 * TC-PRD-04 (Negative / Boundary - Empty Required Review Email, Length = 0):
	 * Submit a review without an email and verify that browser validation blocks it.
	 */
	@Test
	void reviewWithEmptyEmail() {
		submitReview("");
		String error = driver.findElement(By.id("email")).getAttribute("validationMessage");
		assertFalse(error == null || error.isEmpty());
		assertFalse(driver.findElement(By.cssSelector("#review-section .alert-success")).isDisplayed());
	}

	/**
	 * TC-PRD-05 (Positive - EP Short Keyword):
	 * Search for one character and verify that the catalog is filtered, not shown in full.
	 * The site shows no search length limit, so this is not a boundary value.
	 */
	@Test
	void searchOneCharacter() {
		int allProducts = productIds().size();
		search("a");
		assertEquals("SEARCHED PRODUCTS", resultsHeading());
		int found = productIds().size();
		assertTrue(found > 0 && found < allProducts,
				"Expected a filtered list, but found " + found + " of " + allProducts + " products.");
	}

	/**
	 * TC-PRD-06 (Positive - EP Letter Case):
	 * Search for "bLUE tOP" and verify that letter case does not change the result.
	 */
	@Test
	void searchIgnoresLetterCase() {
		search("bLUE tOP");
		assertEquals("SEARCHED PRODUCTS", resultsHeading());
		assertEquals(List.of("1"), productIds());
		assertTrue(driver.findElement(By.cssSelector(".productinfo p")).getText().contains("Blue Top"));
	}

	/**
	 * TC-PRD-07 (EP Empty Keyword):
	 * Search with an empty field and verify that the full catalog is still listed.
	 * This is the site's observed behavior; it shows no "required" rule for search.
	 */
	@Test
	void searchEmptyKeyword() {
		List<String> allProducts = productIds();
		assertFalse(allProducts.isEmpty());
		search("");
		assertEquals("ALL PRODUCTS", resultsHeading());
		assertEquals(allProducts, productIds());
	}

	/**
	 * TC-PRD-08 (Positive - EP Valid Review):
	 * Submit a review with all required fields and verify the thank-you message.
	 */
	@Test
	void reviewWithValidData() {
		submitReview("bua.review@example.com");
		assertTrue(wait.until(ExpectedConditions.textToBePresentInElementLocated(
				By.id("review-section"), "Thank you for your review.")));
	}

	void search(String term) {
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("search_product"))).sendKeys(term);
		safeClick(driver.findElement(By.id("submit_search")));
		// Wait for the results page, so the old catalog is never checked by mistake.
		wait.until(ExpectedConditions.urlContains("/products?search="));
	}

	String resultsHeading() {
		return wait.until(ExpectedConditions.visibilityOfElementLocated(
				By.cssSelector(".features_items h2.title"))).getText().toUpperCase();
	}

	// Google ads can add words to product names, so lists are compared by product ID.
	List<String> productIds() {
		return driver.findElements(By.cssSelector(".features_items .productinfo a.add-to-cart")).stream()
				.map(link -> link.getAttribute("data-product-id")).toList();
	}

	void submitReview(String email) {
		driver.get(PRODUCT_URL);
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("name"))).sendKeys("Mohamed Rafat");
		driver.findElement(By.id("email")).sendKeys(email);
		driver.findElement(By.name("review")).sendKeys("Automated test review.");
		safeClick(driver.findElement(By.id("button-review")));
	}

	private void safeClick(WebElement element) {
		((JavascriptExecutor) driver).executeScript(
				"arguments[0].scrollIntoView({block: 'center'});", element);
		try {
			element.click();
		} catch (ElementClickInterceptedException e) {
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
		}
	}
}
