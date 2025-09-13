package utils;

import org.apache.poi.xssf.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ExcelUtils {
    private static final Logger logger = LoggerFactory.getLogger(ExcelUtils.class);

    private final Path outputFile;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Column indices for better maintainability
    private static final int PHONE_COLUMN = 0;
    private static final int API_TIME_COLUMN = 1;
    private static final int STATUS_COLUMN = 2;
    private static final int TIMESTAMP_COLUMN = 3;
    private static final int URL_COLUMN = 4;

    public ExcelUtils(String filePath) {
        this.outputFile = Path.of(filePath).toAbsolutePath();
        logger.info("Initializing ExcelUtils with file: {}", outputFile);
        initializeExcelFile();
    }

    /**
     * Initialize Excel file with headers if it doesn't exist
     */
    private void initializeExcelFile() {
        try {
            // Create directories if they don't exist
            Files.createDirectories(outputFile.getParent());

            if (!Files.exists(outputFile)) {
                logger.info("Creating new Excel file: {}", outputFile);
                createNewExcelFile();
            } else {
                logger.info("Excel file already exists: {}", outputFile);
                validateExcelFile();
            }
        } catch (Exception e) {
            logger.error("Failed to initialize Excel file", e);
            throw new RuntimeException("Excel initialization failed", e);
        }
    }

    /**
     * Create new Excel file with headers
     */
    private void createNewExcelFile() throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = workbook.createSheet("API_Performance_Results");

            // Create header row with styling
            XSSFRow header = sheet.createRow(0);
            String[] headers = {"Phone", "API_Time_MS", "Status", "Timestamp", "API_URL"};

            // Create header style
            XSSFCellStyle headerStyle = workbook.createCellStyle();
            XSSFFont headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            for (int i = 0; i < headers.length; i++) {
                XSSFCell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            try (FileOutputStream fos = new FileOutputStream(outputFile.toFile())) {
                workbook.write(fos);
            }

            logger.info("New Excel file created successfully");
        }
    }

    /**
     * Validate existing Excel file structure
     */
    private void validateExcelFile() {
        try (FileInputStream fis = new FileInputStream(outputFile.toFile());
             XSSFWorkbook workbook = new XSSFWorkbook(fis)) {

            XSSFSheet sheet = workbook.getSheetAt(0);
            if (sheet.getLastRowNum() < 0) {
                logger.warn("Excel file exists but has no data. This is normal for a new file.");
                return;
            }

            XSSFRow headerRow = sheet.getRow(0);
            if (headerRow == null || headerRow.getLastCellNum() < 3) {
                logger.warn("Excel file may have incorrect structure");
            } else {
                logger.info("Excel file structure validated successfully");
            }

        } catch (Exception e) {
            logger.error("Failed to validate Excel file", e);
            // Create backup and recreate
            createBackupAndRecreate();
        }
    }

    /**
     * Create backup of existing file and recreate
     */
    private void createBackupAndRecreate() {
        try {
            Path backupPath = outputFile.resolveSibling(
                    outputFile.getFileName().toString().replace(".xlsx", "_backup_" +
                            System.currentTimeMillis() + ".xlsx"));

            Files.move(outputFile, backupPath);
            logger.info("Created backup: {}", backupPath);

            createNewExcelFile();
        } catch (Exception e) {
            logger.error("Failed to create backup and recreate file", e);
            throw new RuntimeException("File recovery failed", e);
        }
    }

    /**
     * Append result to Excel file with comprehensive data
     * @param phone Phone number
     * @param timeMs API response time in milliseconds
     * @param status Status of the API call
     * @param apiUrl The API URL that was called
     */
    public synchronized void appendResult(String phone, long timeMs, String status, String apiUrl) {
        int retryCount = 3;
        Exception lastException = null;

        for (int attempt = 1; attempt <= retryCount; attempt++) {
            try {
                writeToExcel(phone, timeMs, status, apiUrl);
                logger.info("Result written successfully: Phone={}, Time={}ms, Status={}",
                        phone, timeMs, status);
                return; // Success, exit retry loop

            } catch (Exception e) {
                lastException = e;
                logger.warn("Attempt {} failed to write to Excel: {}", attempt, e.getMessage());

                if (attempt < retryCount) {
                    try {
                        Thread.sleep(1000 * attempt); // Exponential backoff
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }

        logger.error("Failed to write to Excel after {} attempts", retryCount, lastException);
        throw new RuntimeException("Excel write failed after retries", lastException);
    }

    /**
     * Overloaded method for backward compatibility
     */
    public synchronized void appendResult(String phone, long timeMs) {
        String status = timeMs >= 0 ? "SUCCESS" : (timeMs == -2 ? "FAILED" : "TIMEOUT");
        appendResult(phone, timeMs, status, "");
    }

    /**
     * Write data to Excel file
     */
    private void writeToExcel(String phone, long timeMs, String status, String apiUrl) throws IOException {
        try (FileInputStream fis = new FileInputStream(outputFile.toFile());
             XSSFWorkbook workbook = new XSSFWorkbook(fis)) {

            XSSFSheet sheet = workbook.getSheetAt(0);
            int rowCount = sheet.getLastRowNum() + 1;
            XSSFRow row = sheet.createRow(rowCount);

            // Phone
            row.createCell(PHONE_COLUMN).setCellValue(phone != null ? phone : "unknown");

            // API Time
            if (timeMs >= 0) {
                row.createCell(API_TIME_COLUMN).setCellValue(timeMs);
            } else {
                row.createCell(API_TIME_COLUMN).setCellValue("N/A");
            }

            // Status
            row.createCell(STATUS_COLUMN).setCellValue(status != null ? status : "UNKNOWN");

            // Timestamp
            row.createCell(TIMESTAMP_COLUMN).setCellValue(LocalDateTime.now().format(dateFormatter));

            // API URL
            row.createCell(URL_COLUMN).setCellValue(apiUrl != null ? apiUrl : "");

            try (FileOutputStream fos = new FileOutputStream(outputFile.toFile())) {
                workbook.write(fos);
            }
        }
    }

    /**
     * Get the number of results in the Excel file
     */
    public int getResultCount() {
        try (FileInputStream fis = new FileInputStream(outputFile.toFile());
             XSSFWorkbook workbook = new XSSFWorkbook(fis)) {

            XSSFSheet sheet = workbook.getSheetAt(0);
            return Math.max(0, sheet.getLastRowNum()); // Exclude header row

        } catch (Exception e) {
            logger.error("Failed to get result count", e);
            return 0;
        }
    }

    /**
     * Clear all results (keep headers)
     */
    public synchronized void clearResults() {
        try (FileInputStream fis = new FileInputStream(outputFile.toFile());
             XSSFWorkbook workbook = new XSSFWorkbook(fis)) {

            XSSFSheet sheet = workbook.getSheetAt(0);

            // Remove all rows except header
            int lastRow = sheet.getLastRowNum();
            for (int i = lastRow; i > 0; i--) {
                XSSFRow row = sheet.getRow(i);
                if (row != null) {
                    sheet.removeRow(row);
                }
            }

            try (FileOutputStream fos = new FileOutputStream(outputFile.toFile())) {
                workbook.write(fos);
            }

            logger.info("Excel results cleared successfully");

        } catch (Exception e) {
            logger.error("Failed to clear Excel results", e);
            throw new RuntimeException("Failed to clear results", e);
        }
    }

    /**
     * Get the output file path
     */
    public Path getOutputFilePath() {
        return outputFile;
    }
}