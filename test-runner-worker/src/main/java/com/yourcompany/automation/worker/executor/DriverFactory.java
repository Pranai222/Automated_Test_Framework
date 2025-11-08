package com.yourcompany.automation.worker.executor;

import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.springframework.stereotype.Component;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

/**
 * Manages WebDriver instances using ThreadLocal for thread safety in parallel execution.
 */
@Component
@Slf4j
public class DriverFactory {

    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    // --- THIS IS THE FIX ---
    // Connect to the 'selenium' service name inside the Docker network
    private static final String SELENIUM_GRID_URL = "http://selenium:4444/wd/hub";

    private static final int MAX_CONNECTION_RETRIES = 5;
    private static final Duration RETRY_WAIT_DURATION = Duration.ofSeconds(3);

    public static WebDriver getDriver(String browserType) {
        if (driverThreadLocal.get() == null) {
            log.info("Attempting to create new RemoteWebDriver for thread {} and browser {}", Thread.currentThread().getId(), browserType);
            WebDriver driver = createDriverWithRetry(browserType);
            driverThreadLocal.set(driver);
        }
        return driverThreadLocal.get();
    }

    private static WebDriver createDriverWithRetry(String browserType) {
        int attempt = 0;
        while (attempt < MAX_CONNECTION_RETRIES) {
            try {
                return tryCreateDriver(browserType);
            } catch (RuntimeException e) {
                attempt++;
                log.warn("Failed to create WebDriver session (Attempt {}/{}) for {}. Retrying in {} seconds...",
                        attempt, MAX_CONNECTION_RETRIES, browserType, RETRY_WAIT_DURATION.getSeconds(), e);
                if (attempt >= MAX_CONNECTION_RETRIES) {
                    log.error("Failed to create WebDriver session after {} attempts.", MAX_CONNECTION_RETRIES);
                    throw e;
                }
                try {
                    Thread.sleep(RETRY_WAIT_DURATION.toMillis());
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("WebDriver creation retry interrupted.", ie);
                }
            }
        }
        throw new RuntimeException("Failed to create WebDriver session after multiple retries.");
    }

    private static WebDriver tryCreateDriver(String browserType) {
        RemoteWebDriver driver = null;
        URL gridUrl = null;
        try {
            gridUrl = new URL(SELENIUM_GRID_URL);
            Capabilities capabilities;

            if ("chrome".equalsIgnoreCase(browserType)) {
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--headless");
                options.addArguments("--no-sandbox");
                options.addArguments("--disable-dev-shm-usage");
                options.addArguments("--remote-allow-origins=*");
                capabilities = options;
            } else if ("firefox".equalsIgnoreCase(browserType)) {
                FirefoxOptions options = new FirefoxOptions();
                // options.addArguments("-headless");
                capabilities = options;
            } else {
                log.warn("Unsupported browser type: {}. Defaulting to Chrome.", browserType);
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--headless", "--no-sandbox", "--disable-dev-shm-usage", "--remote-allow-origins=*");
                capabilities = options;
            }

            log.info("Connecting to Selenium Grid at: {}", gridUrl);
            driver = new RemoteWebDriver(gridUrl, capabilities);
            log.info("RemoteWebDriver session created successfully. Session ID: {}", driver.getSessionId());

        } catch (MalformedURLException e) {
            log.error("Invalid Selenium Grid URL: {}", SELENIUM_GRID_URL, e);
            throw new RuntimeException("Invalid Grid URL.", e);
        } catch (Exception e) {
            log.error("Failed to create RemoteWebDriver session for browser: {} at URL: {}", browserType, gridUrl, e);
            throw new RuntimeException("Failed to create WebDriver session.", e);
        }
        return driver;
    }

    public static void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            try {
                log.info("Quitting WebDriver for thread {}", Thread.currentThread().getId());
                driver.quit();
            } catch (Exception e) {
                log.error("Error quitting WebDriver for thread {}", Thread.currentThread().getId(), e);
            } finally {
                driverThreadLocal.remove();
            }
        }
    }
}