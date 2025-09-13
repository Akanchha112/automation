package stepDefinitions;

import hooks.Hooks;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pages.CardPage;
import pages.LoginPage;
import utils.DriverFactory;
import utils.DevToolsUtils;
import utils.ExcelUtils;

import java.time.Duration;


public class Steps {

    private WebDriverWait wait;
    private WebDriver driver = DriverFactory.getDriver();
    private LoginPage loginPage = new LoginPage(driver);
    private CardPage cardPage = new CardPage(driver);
    private DevToolsUtils devTools;
    private ExcelUtils excel;
    private int min_wait_time=10000;
    // fixed OTP
    private final String fixedOtp = "123456";

    @Given("I open the application")
    public void i_open_the_application()  throws Exception{
        driver.get("https://classy-bienenstitch-d3b2a9.netlify.app/"); // replace with real URL
        try{
            Thread.sleep(min_wait_time);
        }catch (Exception e){
            System.out.println(e);
        }
    }

    @Given("I login with phone {string}")
    public void i_login_with_phone(String phone) {
        loginPage.loginWithPhoneAndFixedOtp(phone, fixedOtp);
        System.setProperty("currentPhone", phone);
    }

    @When("I create 10 random cards")
    public void i_create_10_random_cards() {
        cardPage.clickStartDay();
        cardPage.createNCards(1);
    }

    private static final Logger logger = LoggerFactory.getLogger(Steps.class);



    // Timeouts and delays
    private static final int DEFAULT_WAIT_TIMEOUT = 30;
    private static final int SYNC_DELAY_MS = 2000;
    private static final int API_CAPTURE_TIMEOUT_MS = 30000; // 30 seconds

    // XPath constants
    private static final String ICON_XPATH = "//*[@id=\"root\"]/div/div[2]/span/span/span/div[1]/div[2]/div[2]/div[1]/div/div[1]/div/div/div/div/div[2]/div[2]/div[2]/a";
    private static final String SYNC_DATA_XPATH = "//*[@id=\"root\"]/div/div[2]/span/span/span/div[1]/div[2]/div[2]/div[1]/div/div[1]/div/div/div/div/div[1]/div[2]/div/div/div/div[1]/div/span[2]/button";
    private static final String SYNC_BTN_XPATH = "//*[@id=\"root\"]/div/div[2]/span/span/span/div[1]/div[2]/div[2]/div[1]/div/div[1]/div/div/div/div/div[1]/div[2]/div/div/div/div[1]/span/button";



    @When("I click send and capture API time")
    public void i_click_send_and_capture_api_time() throws InterruptedException {
        try {
            logger.info("Starting sync operation and API time capture");

            // Initialize utilities
            initializeUtilities();

            initializeUtilities();

            logger.info("After navigation - API captured: {}", devTools.isApiCaptured());
            logger.info("Captured URL: {}", devTools.getApiUrl());

            // STEP 1: Start listening BEFORE any clicking
            devTools.startListening();
            logger.info("Started listening for API calls");

            // STEP 2: Perform sync operation (this will trigger the API)
            performSyncOperation();

            logger.info("After navigation - API captured: {}", devTools.isApiCaptured());
            logger.info("API duration: {} ms", devTools.getApiDurationMs());
            logger.info("Captured URL: {}", devTools.getApiUrl());

            // STEP 3: Wait for API call to complete
            long duration = devTools.waitForApiCompletion(30000); // 30 second timeout

            // STEP 4: Stop listening
            devTools.stopListening();

            // STEP 5: Process results
            if (duration >= 0 || duration == -2) {
                // Get additional context
                String phone = getCurrentPhone();
                String apiUrl = devTools.getApiUrl();
                String status = determineApiStatus(duration);

                // Save ONE result to Excel
                excel.appendResult(phone, duration, status, apiUrl);

                logger.info("API timing captured successfully. Phone: {}, Duration: {}ms, Status: {}, URL: {}",
                        phone, duration, status, apiUrl);
            } else {
                logger.warn("No API call was captured within timeout period");

                // Save timeout result
                String phone = getCurrentPhone();
                excel.appendResult(phone, -1, "TIMEOUT", "No API detected");
            }


        } catch (Exception e) {
            logger.error("Failed to capture API timing", e);

            // Make sure to stop listening on error
            if (devTools != null) {
                devTools.stopListening();
            }

            handleError(e);
            throw e;
        }
    }

    /**
     * Initialize DevTools and Excel utilities with correct file path
     */
    private void initializeUtilities() {
        try {
            devTools = Hooks.getDevToolsUtils();

            // FIXED: Initialize Excel with reports directory
            excel = Hooks.getExcelUtils();

            if (devTools == null) {
                if (driver instanceof org.openqa.selenium.chrome.ChromeDriver) {
                    org.openqa.selenium.chrome.ChromeDriver chromeDriver = (org.openqa.selenium.chrome.ChromeDriver) driver;
                    devTools = new DevToolsUtils(chromeDriver.getDevTools());
                    logger.info("Created new DevToolsUtils instance");
                } else {
                    throw new IllegalStateException("DevTools only supported with ChromeDriver");
                }
            }

            if (excel == null) {
                throw new IllegalStateException("ExcelUtils not initialized in Hooks");
            }

            logger.info("Utilities initialized successfully");

        } catch (Exception e) {
            logger.error("Failed to initialize utilities", e);
            throw new RuntimeException("Utility initialization failed", e);
        }
    }

    /**
     * Perform the complete sync operation
     * DevTools listeners are already active and will capture the API calls
     */
    private void performSyncOperation() {
        try {
            logger.info("Starting sync operation sequence");

            // Step 1: Click icon
            WebElement icon= driver.findElement(By.xpath(ICON_XPATH));
            icon.click();
            Thread.sleep(SYNC_DELAY_MS);


            // Step 2: Click sync data
//            clickSyncDataWithRetry();
            WebElement syncdata = driver.findElement(By.xpath(SYNC_DATA_XPATH));
            syncdata.click();
            Thread.sleep(SYNC_DELAY_MS);

            // Step 3: Click sync button (this triggers the API)
//            clickSyncButtonWithRetry();

            WebElement syncdatabtn = driver.findElement(By.xpath(SYNC_BTN_XPATH));
            syncdatabtn.click();
            logger.info("Sync operation sequence completed");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Sync operation interrupted", e);
        } catch (Exception e) {
            logger.error("Sync operation failed", e);
            throw new RuntimeException("Sync operation failed", e);
        }
    }






    /**
     * Generic retry mechanism for web element operations
     */
    private void executeWithRetry(String operationName, RetryableOperation operation) {
        int maxRetries = 3;
        Exception lastException = null;

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                operation.execute();
                logger.info("{} succeeded on attempt {}", operationName, attempt);
                return;

            } catch (Exception e) {
                lastException = e;
                logger.warn("{} failed on attempt {}: {}", operationName, attempt, e.getMessage());

                if (attempt < maxRetries) {
                    try {
                        Thread.sleep(1000 * attempt); // Exponential backoff
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Operation interrupted", ie);
                    }
                }
            }
        }

        throw new RuntimeException(operationName + " failed after " + maxRetries + " attempts", lastException);
    }

    /**
     * Capture API timing with enhanced error handling
     */
//    private long captureApiTiming() {
//        logger.info("Waiting for sync API call completion with timeout {}ms...", API_CAPTURE_TIMEOUT_MS);
//
//        // Wait for the API call to complete
//        long duration = devTools.waitForSyncApiCompletion(API_CAPTURE_TIMEOUT_MS);
//
//        // Log the result with detailed information
//        switch ((int) duration) {
//            case -1:
//                logger.warn("API call timed out after {}ms. No sync-bulk API detected.", API_CAPTURE_TIMEOUT_MS);
//                logger.info("Active requests count: {}", devTools.getActiveRequestCount());
//                break;
//            case -2:
//                logger.error("API call failed with network error");
//                break;
//            default:
//                if (duration >= 0) {
//                    logger.info("API call completed successfully in {}ms", duration);
//                    if (duration > 10000) { // Warn if over 10 seconds
//                        logger.warn("API response time is quite high: {}ms", duration);
//                    }
//                } else {
//                    logger.warn("Unexpected duration value: {}", duration);
//                }
//        }
//
//        return duration;
//    }

    /**
     * Get current phone number from various sources
     */
    private String getCurrentPhone() {
        // Try multiple sources for phone number
        String phone = System.getProperty("currentPhone");

        if (phone == null || phone.isEmpty()) {
            phone = System.getenv("CURRENT_PHONE");
        }

        if (phone == null || phone.isEmpty()) {
            try {
                // Try to extract from URL
                String currentUrl = driver.getCurrentUrl();
                phone = extractPhoneFromUrl(currentUrl);
                if (phone != null) {
                    logger.debug("Extracted phone from URL: {}", phone);
                }
            } catch (Exception e) {
                logger.warn("Could not extract phone from URL", e);
            }
        }

        if (phone == null || phone.isEmpty()) {
            phone = "unknown_" + System.currentTimeMillis();
            logger.warn("Could not determine phone number, using: {}", phone);
        }

        return phone;
    }

    /**
     * Extract phone number from URL if available
     */
    private String extractPhoneFromUrl(String url) {
        if (url == null) return null;

        // Common patterns for phone in URL
        String[] patterns = {
                "phone=([^&]+)",
                "mobile=([^&]+)",
                "number=([^&]+)",
                "/([0-9]{10,15})/"  // Direct phone number pattern
        };

        for (String pattern : patterns) {
            java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
            java.util.regex.Matcher m = p.matcher(url);
            if (m.find()) {
                return m.group(1);
            }
        }

        return null;
    }

    /**
     * Determine API status based on duration
     */
    private String determineApiStatus(long duration) {
        if (duration >= 0) {
            if (duration < 1000) {
                return "SUCCESS_FAST";
            } else if (duration < 5000) {
                return "SUCCESS_NORMAL";
            } else if (duration < 15000) {
                return "SUCCESS_SLOW";
            } else {
                return "SUCCESS_VERY_SLOW";
            }
        } else if (duration == -2) {
            return "FAILED";
        } else {
            return "TIMEOUT";
        }
    }

    /**
     * Handle errors and save error information
     */
    private void handleError(Exception e) {
        try {
            String phone = getCurrentPhone();
            String errorStatus = "ERROR_" + e.getClass().getSimpleName();
            String errorMessage = e.getMessage();
            if (errorMessage == null) {
                errorMessage = "Unknown error occurred";
            }

            // Save error to Excel with duration -3 to indicate error
            excel.appendResult(phone, -3, errorStatus, "Error: " + errorMessage);
            logger.info("Error information saved to Excel for phone: {}", phone);

        } catch (Exception excelError) {
            logger.error("Failed to save error to Excel", excelError);
        }
    }

    /**
     * Debug method to check DevTools status
     */
//    @When("I check DevTools status")
//    public void checkDevToolsStatus() {
//        try {
//            initializeUtilities();
//            logger.info("DevTools status check:");
//            logger.info("- DevTools instance: {}", devTools != null ? "Available" : "Not available");
//            logger.info("- Active requests: {}", devTools != null ? devTools.getActiveRequestCount() : "N/A");
//            logger.info("- Last API URL: {}", devTools != null ? devTools.getLastSyncApiUrl() : "N/A");
//            logger.info("- Last API duration: {}", devTools != null ? devTools.getLastSyncApiDurationMs() : "N/A");
//        } catch (Exception e) {
//            logger.error("DevTools status check failed", e);
//        }
//    }

    /**
     * Alternative sync method with custom XPaths (for flexibility)
     */
    @When("I perform sync operation with custom selectors")
    public void performSyncWithCustomSelectors() {
        // This method allows for different XPaths or selectors
        // Implementation would be similar but with configurable selectors
        logger.info("Custom sync operation - implement as needed");
        // You can add parameters to this method to accept custom XPaths
    }

    /**
     * Clean up method - call this at the end of scenarios if needed
     */
    @When("I cleanup DevTools resources")
    public void cleanupDevToolsResources() {
        if (devTools != null) {
            devTools.cleanup();
            logger.info("DevTools resources cleaned up");
        }
    }

    /**
     * Functional interface for retry operations
     */
    @FunctionalInterface
    private interface RetryableOperation {
        void execute() throws Exception;
    }
}
