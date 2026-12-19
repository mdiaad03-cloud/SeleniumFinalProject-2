package com.bua.automation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ProductsTests {
	WebDriver driver;
	WebDriverWait wait;

	@BeforeEach
	void setUp() {
		driver = new ChromeDriver();
		driver.manage().window().maximize();
		wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		driver.get("https://automationexercise.com/products");
	}

	@AfterEach
	void tearDown() {
		if (driver != null)
			driver.quit();
	}

	void search(String term) {
		driver.findElement(By.id("search_product")).sendKeys(term);
		driver.findElement(By.id("submit_search")).click();
	}

	@Test
	void searchExistingProduct() {
		search("Blue Top");
		assertTrue(driver.findElement(By.cssSelector(".features_items")).getText().contains("Blue Top"));
	}

	@Test
	void searchMissingProduct() {
		search("zzzznotaproduct123");
		assertEquals(0, driver.findElements(By.className("product-image-wrapper")).size());
	}

	@Test
	void viewProductDetails() {
		driver.get(driver.findElement(By.cssSelector("a[href='/product_details/1']")).getAttribute("href"));
		assertEquals("Blue Top",
				wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".product-information h2")))
						.getText());
	}

	@Test
	void searchOneCharacter() {
		search("a");
		assertFalse(driver.findElements(By.className("product-image-wrapper")).isEmpty());
	}
}
