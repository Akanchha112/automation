package hooks;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Scenario;
import utils.DriverFactory;
import utils.DevToolsUtils;
import utils.ExcelUtils;

import java.io.IOException;

public class Hooks {
    public static DevToolsUtils devToolsUtils;
    public static ExcelUtils excelUtils;

    /**
     * Initialize global driver once before all scenarios
     */
    @BeforeAll
    public static void beforeAllScenarios() throws IOException {
        System.out.println("=== Initializing Global Chrome Driver ===");
        DriverFactory.initGlobalDriver();

        // Initialize Excel once for all tests
        String excelFilePath = System.getProperty("excel.output.path", "reports/results.xlsx");

        // Create reports directory if it doesn't exist
        java.nio.file.Path reportsDir = java.nio.file.Paths.get("reports");
        if (!java.nio.file.Files.exists(reportsDir)) {
            java.nio.file.Files.createDirectories(reportsDir);
//            logger.info("Created reports directory: {}", reportsDir.toAbsolutePath());
        }

        excelUtils = new ExcelUtils(excelFilePath);
        System.out.println("=== Global Setup Complete ===");
    }

    /**
     * Setup for each individual scenario (creates new tab)
     */
    @Before
    public void beforeScenario(Scenario scenario) {
        System.out.println("=== Starting Scenario: " + scenario.getName() + " ===");

        // This will create a new tab for this test case
        DriverFactory.initDriver();

        // Get the shared DevToolsUtils instance
        devToolsUtils = DriverFactory.getDevToolsUtils();

        // Clear any previous API data for this scenario
//        devToolsUtils.clearLast();

        System.out.println("=== Scenario Setup Complete - Tab Count: " + DriverFactory.getTabCount() + " ===");
    }

    /**
     * Cleanup after each scenario (closes current tab)
     */
    @After
    public void afterScenario(Scenario scenario) {
        System.out.println("=== Finishing Scenario: " + scenario.getName() + " ===");

        try {
            // Log scenario status
            if (scenario.isFailed()) {
                System.out.println("❌ Scenario FAILED: " + scenario.getName());
            } else {
                System.out.println("✅ Scenario PASSED: " + scenario.getName());
            }

            // Close the current tab (but keep the main window open)
//            DriverFactory.closeCurrentTab();

        } catch (Exception e) {
            System.err.println("Error during scenario cleanup: " + e.getMessage());
        }

        System.out.println("=== Scenario Cleanup Complete - Remaining Tabs: " + DriverFactory.getTabCount() + " ===");
    }

    /**
     * Final cleanup after all scenarios (quits the global driver)
     */
    @AfterAll
    public static void afterAllScenarios() {
        System.out.println("=== Final Cleanup - Quitting Global Driver ===");

        try {
            // Log final statistics
            if (excelUtils != null) {
                int resultCount = excelUtils.getResultCount();
                System.out.println("Total results captured across all scenarios: " + resultCount);
                System.out.println("Results saved to: " + excelUtils.getOutputFilePath());
            }

            // Quit the global driver and cleanup all resources
//            DriverFactory.quitGlobalDriver();

        } catch (Exception e) {
            System.err.println("Error during final cleanup: " + e.getMessage());
        }

        System.out.println("=== All Tests Complete ===");
    }

    /**
     * Get DevToolsUtils instance
     */
    public static DevToolsUtils getDevToolsUtils() {
        if (devToolsUtils == null) {
            throw new IllegalStateException("DevToolsUtils not initialized. Run @Before hook first.");
        }
        return devToolsUtils;
    }

    /**
     * Get ExcelUtils instance
     */
    public static ExcelUtils getExcelUtils() {
        if (excelUtils == null) {
            throw new IllegalStateException("ExcelUtils not initialized. Run @BeforeAll hook first.");
        }
        return excelUtils;
    }

    /**
     * Navigate to a specific URL in the current tab
     */
    public static void navigateToUrl(String url) {
        DriverFactory.navigateToUrl(url);
    }

    /**
     * Get current tab information for debugging
     */
    public static String getCurrentTabInfo() {
        return "Current Tab: " + DriverFactory.getCurrentTabHandle() +
                ", Total Tabs: " + DriverFactory.getTabCount();
    }
}
