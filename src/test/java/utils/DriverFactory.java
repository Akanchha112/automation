package utils;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.devtools.DevTools;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Set;

public class DriverFactory {
    private static final Logger logger = LoggerFactory.getLogger(DriverFactory.class);

    // Global driver instance (shared across all tests)
    private static ChromeDriver globalDriver;
    private static DevTools globalDevTools;
    private static DevToolsUtils globalDevToolsUtils;

    // ThreadLocal for current tab handle (per test case)
    private static ThreadLocal<String> currentTabHandle = new ThreadLocal<>();
    private static ThreadLocal<String> originalTabHandle = new ThreadLocal<>();

    /**
     * Initialize the global driver (called once)
     */
    public static void initGlobalDriver() {
        if (globalDriver == null) {
            try {
                logger.info("Initializing global ChromeDriver...");

                // Point directly to your local chromedriver.exe
                System.setProperty("webdriver.chrome.driver", "src/test/resources/driver/chromedriver140.exe");

                ChromeOptions options = new ChromeOptions();

                // Essential options for DevTools
                options.addArguments("--remote-allow-origins=*");
                options.addArguments("--disable-web-security");
                options.addArguments("--allow-running-insecure-content");

                // Optional: Performance optimizations
                options.addArguments("--no-sandbox");
                options.addArguments("--disable-dev-shm-usage");
                options.addArguments("--disable-gpu");

                // Window size
                options.addArguments("--window-size=1920,1080");

                // Create global driver
                globalDriver = new ChromeDriver(options);
                globalDriver.manage().window().maximize();

                // Initialize DevTools
                globalDevTools = globalDriver.getDevTools();
                globalDevTools.createSession();

                // Initialize DevToolsUtils
                globalDevToolsUtils = new DevToolsUtils(globalDevTools);

                // Store the original tab handle
                originalTabHandle.set(globalDriver.getWindowHandle());

                logger.info("Global ChromeDriver initialized successfully");

            } catch (Exception e) {
                logger.error("Failed to initialize global ChromeDriver", e);
                throw new RuntimeException("Global driver initialization failed", e);
            }
        }
    }

    /**
     * Initialize driver for current test (creates new tab)
     */
    public static void initDriver() {
        try {
            // Initialize global driver if not already done
            initGlobalDriver();

            // Create new tab for this test case
            createNewTab();

            logger.info("Driver initialized for current test case");

        } catch (Exception e) {
            logger.error("Failed to initialize driver for test case", e);
            throw new RuntimeException("Driver initialization failed", e);
        }
    }

    /**
     * Create a new tab and switch to it
     */
    private static void createNewTab() {
        try {
            // Get current number of tabs
            Set<String> beforeTabs = globalDriver.getWindowHandles();

            // Open new tab using JavaScript
            JavascriptExecutor js = (JavascriptExecutor) globalDriver;
            js.executeScript("window.open('','_blank');");

            // Wait for new tab to be created
            Thread.sleep(1000);

            // Get all tabs after opening new one
            Set<String> afterTabs = globalDriver.getWindowHandles();

            // Find the new tab handle
            String newTabHandle = null;
            for (String handle : afterTabs) {
                if (!beforeTabs.contains(handle)) {
                    newTabHandle = handle;
                    break;
                }
            }

            if (newTabHandle != null) {
                // Switch to new tab
                globalDriver.switchTo().window(newTabHandle);
                currentTabHandle.set(newTabHandle);
                logger.info("Created and switched to new tab: {}", newTabHandle);
            } else {
                throw new RuntimeException("Failed to create new tab");
            }

        } catch (Exception e) {
            logger.error("Failed to create new tab", e);
            throw new RuntimeException("New tab creation failed", e);
        }
    }

    /**
     * Get the current driver instance
     */
    public static WebDriver getDriver() {
        if (globalDriver == null) {
            throw new IllegalStateException("Global driver not initialized. Call initGlobalDriver() first.");
        }
        return globalDriver;
    }

    /**
     * Get DevTools instance
     */
    public static DevTools getDevTools() {
        if (globalDevTools == null) {
            throw new IllegalStateException("DevTools not initialized. Call initGlobalDriver() first.");
        }
        return globalDevTools;
    }

    /**
     * Get DevToolsUtils instance
     */
    public static DevToolsUtils getDevToolsUtils() {
        if (globalDevToolsUtils == null) {
            throw new IllegalStateException("DevToolsUtils not initialized. Call initGlobalDriver() first.");
        }
        return globalDevToolsUtils;
    }

    /**
     * Close current tab (called after each test case)
     */
    public static void closeCurrentTab() {
        try {
            String currentTab = currentTabHandle.get();
            if (currentTab != null && globalDriver != null) {

                // Get all open tabs
                Set<String> allTabs = globalDriver.getWindowHandles();

                if (allTabs.size() > 1) {
                    // Close current tab
                    globalDriver.close();

                    // Switch to original tab or any remaining tab
                    String originalTab = originalTabHandle.get();
                    if (originalTab != null && allTabs.contains(originalTab)) {
                        globalDriver.switchTo().window(originalTab);
                    } else {
                        // Switch to first available tab
                        String firstTab = allTabs.iterator().next();
                        globalDriver.switchTo().window(firstTab);
                    }

                    logger.info("Closed tab: {}", currentTab);
                } else {
                    logger.info("Only one tab remaining, not closing");
                }

                // Clean up thread local
                currentTabHandle.remove();
            }

        } catch (Exception e) {
            logger.error("Error closing current tab", e);
        }
    }

    /**
     * Quit the global driver (called at the end of all tests)
     */
    public static void quitGlobalDriver() {
        try {
            // Cleanup DevToolsUtils
            if (globalDevToolsUtils != null) {
                globalDevToolsUtils.cleanup();
                globalDevToolsUtils = null;
            }

            // Close DevTools session
            if (globalDevTools != null) {
                try {
                    globalDevTools.close();
                } catch (Exception e) {
                    logger.warn("Error closing DevTools session", e);
                }
                globalDevTools = null;
            }

            // Quit global driver
            if (globalDriver != null) {
                globalDriver.quit();
                globalDriver = null;
            }

            // Clean up thread locals
            currentTabHandle.remove();
            originalTabHandle.remove();

            logger.info("Global driver and DevTools cleaned up successfully");

        } catch (Exception e) {
            logger.error("Error during global driver cleanup", e);
        }
    }

    /**
     * Check if global driver is initialized
     */
    public static boolean isGlobalDriverInitialized() {
        return globalDriver != null;
    }

    /**
     * Get current tab handle
     */
    public static String getCurrentTabHandle() {
        return currentTabHandle.get();
    }

    /**
     * Get total number of open tabs
     */
    public static int getTabCount() {
        if (globalDriver != null) {
            return globalDriver.getWindowHandles().size();
        }
        return 0;
    }

    /**
     * Switch to tab by handle
     */
    public static void switchToTab(String tabHandle) {
        if (globalDriver != null && tabHandle != null) {
            globalDriver.switchTo().window(tabHandle);
            currentTabHandle.set(tabHandle);
            logger.info("Switched to tab: {}", tabHandle);
        }
    }

    /**
     * Navigate to URL in current tab
     */
    public static void navigateToUrl(String url) {
        if (globalDriver != null) {
            globalDriver.navigate().to(url);
            logger.info("Navigated to: {}", url);
        }
    }
}