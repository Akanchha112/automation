package utils;

import org.openqa.selenium.devtools.DevTools;
import org.openqa.selenium.devtools.v139.network.Network;
import org.openqa.selenium.devtools.v139.network.model.MonotonicTime;
import org.openqa.selenium.devtools.v139.network.model.RequestId;
import org.openqa.selenium.devtools.v139.network.model.TimeSinceEpoch;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicBoolean;

public class DevToolsUtils {
    private static final Logger logger = LoggerFactory.getLogger(DevToolsUtils.class);

    private final DevTools devTools;

    // Simple tracking variables
    private final AtomicBoolean isListening = new AtomicBoolean(false);
    private final AtomicBoolean apiCaptured = new AtomicBoolean(false);
    private final AtomicLong apiStartTime = new AtomicLong(-1);
    private final AtomicLong apiDuration = new AtomicLong(-1);
    private final AtomicReference<String> apiUrl = new AtomicReference<>("");
    private final AtomicReference<RequestId> capturedRequestId = new AtomicReference<>();

    public DevToolsUtils(DevTools devTools) {
        this.devTools = devTools;
        setupNetworkListeners();
    }

    /**
     * Start listening for API calls - call this BEFORE clicking sync button
     */
    public void startListening() {
        isListening.set(true);
        apiCaptured.set(false);
        apiStartTime.set(-1);
        apiDuration.set(-1);
        apiUrl.set("");
        capturedRequestId.set(null);

        logger.info("Started listening for API calls");
    }

    /**
     * Stop listening for API calls
     */
    public void stopListening() {
        isListening.set(false);
        logger.info("Stopped listening for API calls");
    }

    /**
     * Setup network listeners once - they will only capture when isListening = true
     */
    private void setupNetworkListeners() {
        try {
            devTools.send(Network.enable(
                    java.util.Optional.empty(),
                    java.util.Optional.empty(),
                    java.util.Optional.empty(),
                    java.util.Optional.empty()
            ));

            // Capture ANY API request (not just sync-bulk)
            devTools.addListener(Network.requestWillBeSent(), request -> {
                // Only capture if we're listening and haven't captured yet
                if (isListening.get() && !apiCaptured.get()) {

                    String url = request.getRequest().getUrl();

                    // Capture the FIRST API request after we start listening
                    // (You can add filtering here if needed)
                    if (isApiRequest(url)) {
                        RequestId requestId = request.getRequestId();
                        MonotonicTime timestamp = request.getTimestamp();
                        long startTime = System.currentTimeMillis(); // Use system time for accuracy

                        apiStartTime.set(startTime);
                        apiUrl.set(url);
                        capturedRequestId.set(requestId);

                        logger.info("Captured API request: {} at {}", url, startTime);
                    }
                }
            });

            // Capture when request completes
            devTools.addListener(Network.loadingFinished(), loadingFinished -> {
                RequestId requestId = loadingFinished.getRequestId();

                // Only process if this is our captured request
                if (capturedRequestId.get() != null && capturedRequestId.get().equals(requestId)) {
                    long endTime = System.currentTimeMillis();
                    long startTime = apiStartTime.get();

                    if (startTime != -1) {
                        long duration = endTime - startTime;
                        apiDuration.set(duration);
                        apiCaptured.set(true);

                        logger.info("API request completed: {} ms for URL: {}", duration, apiUrl.get());

                        // Automatically stop listening after first API is captured
                        stopListening();
                    }
                }
            });

            // Handle failed requests
            devTools.addListener(Network.loadingFailed(), loadingFailed -> {
                RequestId requestId = loadingFailed.getRequestId();

                if (capturedRequestId.get() != null && capturedRequestId.get().equals(requestId)) {
                    apiDuration.set(-2); // -2 indicates failure
                    apiCaptured.set(true);

                    logger.error("API request failed: {} for URL: {}",
                            loadingFailed.getErrorText(), apiUrl.get());

                    stopListening();
                }
            });

            logger.info("Network listeners setup successfully");

        } catch (Exception e) {
            logger.error("Failed to setup network listeners", e);
            throw new RuntimeException("DevTools network setup failed", e);
        }
    }

    /**
     * Simple check if URL is an API request
     * This captures ANY API call - you can make it more specific if needed
     */
    private boolean isApiRequest(String url) {
        if (url == null) return false;

        String lowerUrl = url.toLowerCase();

        // Capture any API-looking request - adjust these patterns as needed
        return lowerUrl.contains("/api/") ||
                lowerUrl.contains(".json") ||
                lowerUrl.contains("sync") ||
                lowerUrl.contains("ajax") ||
                (lowerUrl.startsWith("http") && !lowerUrl.contains(".css") &&
                        !lowerUrl.contains(".js") && !lowerUrl.contains(".png") &&
                        !lowerUrl.contains(".jpg") && !lowerUrl.contains(".ico"));
    }

    /**
     * Wait for API to complete with timeout
     */
    public long waitForApiCompletion(long timeoutMs) {
        long start = System.currentTimeMillis();

        logger.info("Waiting for API completion with timeout: {} ms", timeoutMs);
        logger.info("Currently listening: {}", isListening.get());

        while (System.currentTimeMillis() - start < timeoutMs) {
            if (apiCaptured.get()) {
                long duration = apiDuration.get();
                logger.info("✅ API captured successfully: {} ms for URL: {}", duration, apiUrl.get());
                return duration;
            }

            // DEBUG: Print status every 5 seconds
            long elapsed = System.currentTimeMillis() - start;
            if (elapsed % 5000 < 100) { // Print roughly every 5 seconds
                logger.info("DEBUG: Still waiting... {} ms elapsed, listening: {}, captured: {}",
                        elapsed, isListening.get(), apiCaptured.get());
            }

            try {
                Thread.sleep(50); // Check every 50ms
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return -1;
            }
        }

        logger.warn("❌ API capture timed out after {} ms", timeoutMs);
        logger.warn("Final status - listening: {}, captured: {}, capturedRequestId: {}",
                isListening.get(), apiCaptured.get(), capturedRequestId.get());
        return -1; // Timeout
    }

    /**
     * Wait for API with default timeout
     */
    public long waitForApiCompletion() {
        return waitForApiCompletion(30000); // 30 seconds
    }

    /**
     * Get the captured API duration
     */
    public long getApiDurationMs() {
        return apiDuration.get();
    }

    /**
     * Get the captured API URL
     */
    public String getApiUrl() {
        return apiUrl.get();
    }

    /**
     * Check if API was captured
     */
    public boolean isApiCaptured() {
        return apiCaptured.get();
    }

    /**
     * Check if currently listening
     */
    public boolean isCurrentlyListening() {
        return isListening.get();
    }

    /**
     * Clear captured data
     */
    public void clearCapturedData() {
        apiCaptured.set(false);
        apiStartTime.set(-1);
        apiDuration.set(-1);
        apiUrl.set("");
        capturedRequestId.set(null);
        logger.debug("Cleared captured API data");
    }

    /**
     * Cleanup resources
     */
    public void cleanup() {
        stopListening();
        clearCapturedData();
        logger.info("DevToolsUtils cleaned up successfully");
    }
}