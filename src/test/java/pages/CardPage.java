package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.interactions.Actions;

import java.time.Duration;
import java.util.List;
import java.util.Random;

public class CardPage {
    private WebDriver driver;
    private WebDriverWait wait;
    private Actions actions;
    private final Random random = new Random();

    // Configuration constants
    private static final int MAX_RETRIES = 3;
    private static final int WAIT_SECONDS = 15;

    // Buttons
    private By startDayBtn = By.xpath("//*[@id=\"root\"]/div/div[2]/span/span/span/div[1]/div[2]/div[2]/div[1]/div/div[1]/div/div/div/div/div[1]/div/div/div/div/span/div/div/div/div[3]/div[1]/span[1]/button");
    private By parivarCardRegBtn = By.xpath("//*[@id=\"root\"]/div/div[2]/span/span/span/div[1]/div[2]/div[2]/div[1]/div/div[1]/div/div/div/div/div[1]/div/div/div/div/span/div/div/div/div[3]/div[2]/span/div");
    private By sendCodeBtn = By.xpath("//*[@id=\"root\"]/div/div[2]/span/span/span/div[1]/div[2]/div[2]/div[1]/div/div[2]/div/div[2]/div/div/div/span/div/div/span/button");
    private By createCardBtn = By.xpath("//*[@id=\"root\"]/div/div[2]/span/span/span/div[1]/div[2]/div[2]/div[1]/div/div[2]/div/div[2]/div/div/div/span/div/div/span/button");
    private By createNewCardBtn = By.xpath("//*[@id=\"root\"]/div/div[2]/span/span/span/div[1]/div[2]/div[2]/div[1]/div/div[2]/div/div[2]/div/div/span/div/div/div/div[1]/span[3]/button");
    private By backBtn = By.xpath("//*[@id=\"root\"]/div/div[2]/span/span/span/div[1]/div[2]/div[2]/div[1]/div/div[2]/div/div[1]/div/span[1]/button/div");
    private By saveBtn = By.xpath("//*[@id=\"root\"]/div/div[2]/span/span/span/div[1]/div[2]/div[2]/div[1]/div/div[1]/div/div/div/div/div[1]/div/div/div/div/span/div/div/div/div[3]/div[3]/span[2]/button");

    // Dropdowns & Inputs (Address)
    private By districtDropdown = By.xpath("//*[@id=\"root\"]/div/div[2]/span/span/span/div[1]/div[2]/div[2]/div[1]/div/div[1]/div/div/div/div/div[1]/div/div/div/div/span/div/div/div/div[3]/div[3]/div[2]/div");
    private By vidhanSabhaDropdown = By.xpath("//*[@id=\"root\"]/div/div[2]/span/span/span/div[1]/div[2]/div[2]/div[1]/div/div[1]/div/div/div/div/div[1]/div/div/div/div/span/div/div/div/div[3]/div[3]/div[3]/div");
    private By blockDropdown = By.xpath("//*[@id=\"root\"]/div/div[2]/span/span/span/div[1]/div[2]/div[2]/div[1]/div/div[1]/div/div/div/div/div[1]/div/div/div/div/span/div/div/div/div[3]/div[3]/div[4]/div/div");
    private By gramPanchayatDropdown = By.xpath("//*[@id=\"root\"]/div/div[2]/span/span/span/div[1]/div[2]/div[2]/div[1]/div/div[1]/div/div/div/div/div[1]/div/div/div/div/span/div/div/div/div[3]/div[3]/div[5]/div/div");
    private By gaavDropdown = By.xpath("//*[@id=\"root\"]/div/div[2]/span/span/span/div[1]/div[2]/div[2]/div[1]/div/div[1]/div/div/div/div/div[1]/div/div/div/div/span/div/div/div/div[3]/div[3]/div[6]/div");
    private By wardInput = By.xpath("//*[@id=\"root\"]/div/div[2]/span/span/span/div[1]/div[2]/div[2]/div[1]/div/div[1]/div/div/div/div/div[1]/div/div/div/div/span/div/div/div/div[3]/div[3]/div[7]/span/span/input");

    // Form inputs
    private By nameInput = By.xpath("//*[@id=\"root\"]/div/div[2]/span/span/span/div[1]/div[2]/div[2]/div[1]/div/div[2]/div/div[2]/div/div/div/span/div/div/div[2]/div[3]/span/span/input");
    private By cardNumberInput = By.xpath("//*[@id=\"root\"]/div/div[2]/span/span/span/div[1]/div[2]/div[2]/div[1]/div/div[2]/div/div[2]/div/div/div/span/div/div/div[2]/div[4]/div/span[2]/span/input");
    private By phoneInput = By.xpath("//*[@id=\"root\"]/div/div[2]/span/span/span/div[1]/div[2]/div[2]/div[1]/div/div[2]/div/div[2]/div/div/div/span/div/div/div[2]/div[5]/div[1]/span/span/input");
    private By familyIdInput = By.xpath("//*[@id=\"root\"]/div/div[2]/span/span/span/div[1]/div[2]/div[2]/div[1]/div/div[2]/div/div[2]/div/div/div/span/div/div/div[2]/div[5]/div[2]/span/span/input");
    private By radioYes = By.xpath("//*[@id=\"root\"]/div/div[2]/span/span/span/div[1]/div[2]/div[2]/div[1]/div/div[2]/div/div[2]/div/div/div/span/div/div/div[2]/div[6]/div[1]/div/div/div/span[3]/button");
    private By otpInput = By.xpath("//*[@id=\"root\"]/div/div[2]/span/span/span/div[1]/div[2]/div[2]/div[1]/div/div[2]/div/div[2]/div/div/div/span/div/div/div[2]/div[5]/div[2]/span[1]/span/input");

    public CardPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(WAIT_SECONDS));
        this.actions = new Actions(driver);
    }

    // Main methods
    public void clickStartDay() {
        try {
            Thread.sleep(2000);
            WebElement startBtn = wait.until(ExpectedConditions.elementToBeClickable(startDayBtn));
            scrollIntoView(startBtn);
            startBtn.click();
        } catch (Exception e) {
            throw new RuntimeException("Failed to click Start Day button: " + e.getMessage(), e);
        }
    }

    private void selectAddressAndSave() throws InterruptedException {
        By districtDropdownOption = By.xpath("/html/body/div[4]/div/div[2]/div/div/div[2]/div[3]/div/div/div/div/div[3]");
        By vidhanSabhaDropdownOptions = By.xpath("/html/body/div[5]/div/div[2]/div/div/div[2]/div[3]/div/div/div/div/div[3]");
        By blockDropdownOptions = By.xpath("/html/body/div[6]/div/div[2]/div/div/div[2]/div[3]/div/div/div/div/div[3]");
        By gramPanchayatDropdownOptions = By.xpath("/html/body/div[7]/div/div[2]/div/div/div[2]/div[3]/div/div/div/div/div[3]");
        By gaavDropdownOptions = By.xpath("/html/body/div[8]/div/div[2]/div/div/div[2]/div[3]/div/div/div/div/div[3]");

        selectDropdownWithRetry(districtDropdown, districtDropdownOption);
        selectDropdownWithRetry(vidhanSabhaDropdown, vidhanSabhaDropdownOptions);
        selectDropdownWithRetry(blockDropdown, blockDropdownOptions);
        selectDropdownWithRetry(gramPanchayatDropdown, gramPanchayatDropdownOptions);
        selectDropdownWithRetry(gaavDropdown, gaavDropdownOptions);

        enterWardWithRetry();

        WebElement saveButton = wait.until(ExpectedConditions.elementToBeClickable(saveBtn));
        scrollIntoView(saveButton);
        saveButton.click();

        handleAlert();
    }

    private void selectDropdownWithRetry(By dropdownLocator, By optionsContainerLocator) throws InterruptedException {
        for (int attempt = 0; attempt < MAX_RETRIES; attempt++) {
            try {
                // Clear focus
                actions.sendKeys(Keys.ESCAPE).perform();
                Thread.sleep(300);

                // Click dropdown
                WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(dropdownLocator));
                scrollIntoView(dropdown);
                Thread.sleep(500);
                dropdown.click();

                // Wait for options
                Thread.sleep(1500);
                WebElement optionsContainer = wait.until(ExpectedConditions.visibilityOfElementLocated(optionsContainerLocator));

                List<WebElement> options = optionsContainer.findElements(By.xpath("./div"));

                if (options.isEmpty()) {
                    Thread.sleep(1000);
                    options = optionsContainer.findElements(By.xpath("./div"));
                }

                if (!options.isEmpty()) {
                    int bound = Math.max(1, options.size() - 1);
                    int choice = random.nextInt(bound);
                    WebElement selectedOption = options.get(choice);

                    try {
                        actions.moveToElement(selectedOption).click().perform();
                    } catch (Exception e) {
                        selectedOption.click();
                    }

                    Thread.sleep(500);
                    return; // Success
                }
            } catch (Exception e) {
                System.out.println("Dropdown attempt " + (attempt + 1) + " failed: " + e.getMessage());
                if (attempt == MAX_RETRIES - 1) {
                    throw new RuntimeException("Failed to select dropdown after " + MAX_RETRIES + " attempts");
                }
                Thread.sleep(1000);
            }
        }
    }

    private void enterWardWithRetry() throws InterruptedException {
        for (int attempt = 0; attempt < MAX_RETRIES; attempt++) {
            try {
                actions.sendKeys(Keys.ESCAPE).perform();
                Thread.sleep(300);

                WebElement wardElement = wait.until(ExpectedConditions.elementToBeClickable(wardInput));
                scrollIntoView(wardElement);
                Thread.sleep(1000);

                wardElement.clear();
                Thread.sleep(300);

                int ward = 1 + random.nextInt(50);
                String wardValue = String.valueOf(ward);

                // Try Actions first
                try {
                    actions.moveToElement(wardElement).click().sendKeys(wardValue).perform();
                } catch (Exception e) {
                    // Fallback to direct input
                    wardElement.click();
                    wardElement.sendKeys(wardValue);
                }

                Thread.sleep(300);

                // Validate input
                String enteredValue = wardElement.getAttribute("value");
                if (wardValue.equals(enteredValue)) {
                    System.out.println("Ward entered successfully: " + wardValue);
                    return;
                }

            } catch (Exception e) {
                System.out.println("Ward entry attempt " + (attempt + 1) + " failed: " + e.getMessage());
                if (attempt == MAX_RETRIES - 1) {
                    throw new RuntimeException("Failed to enter ward after " + MAX_RETRIES + " attempts");
                }
                Thread.sleep(1000);
            }
        }
    }

    private void registerParivarCard() throws InterruptedException {
        Thread.sleep(1000);

        WebElement regButton = wait.until(ExpectedConditions.elementToBeClickable(parivarCardRegBtn));
        scrollIntoView(regButton);
        regButton.click();

        Thread.sleep(1000);

        enterTextWithRetry(nameInput, randomIndianName());
        enterTextWithRetry(cardNumberInput, generateValidCardNumber());
        enterTextWithRetry(phoneInput, generatePhoneNumber());
        enterTextWithRetry(familyIdInput, String.valueOf(1000 + random.nextInt(9000)));

        WebElement radioButton = wait.until(ExpectedConditions.elementToBeClickable(radioYes));
        scrollIntoView(radioButton);
        radioButton.click();

        WebElement sendButton = wait.until(ExpectedConditions.elementToBeClickable(sendCodeBtn));
        sendButton.click();
        Thread.sleep(500);
        int maxAttempts = 5;
        int attempts = 0;
        while (attempts < maxAttempts) {
            try {
                // short wait for any alert
                Thread.sleep(1000);
                WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(2));
                Alert alert = shortWait.until(ExpectedConditions.alertIsPresent());
                String alertText = alert.getText();
                if (alertText != null && alertText.toLowerCase().contains("card number already exist")) {
                    alert.accept(); // close the popup
                    // try a new card number and retry sending code
                    enterTextWithRetry(cardNumberInput, generateValidCardNumber());
                    sendButton.click();
                    Thread.sleep(1500);
                    attempts++;
                    continue; // check again if another popup appears
                } else {
                    // some other alert — accept and break so original flow can handle it
                    alert.accept();
                    break;
                }
            } catch (org.openqa.selenium.TimeoutException te) {
                // no alert appeared within the short wait -> proceed normally
                break;
            }
        }
        Thread.sleep(1500);


        enterTextWithRetry(otpInput, "123456");

        WebElement createButton = wait.until(ExpectedConditions.elementToBeClickable(createCardBtn));
        createButton.click();
    }

    private void enterTextWithRetry(By locator, String text) throws InterruptedException {
        for (int attempt = 0; attempt < MAX_RETRIES; attempt++) {
            try {
                WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
                scrollIntoView(element);
                Thread.sleep(300);

                element.clear();
                Thread.sleep(200);

                try {
                    actions.moveToElement(element).click().sendKeys(text).perform();
                } catch (Exception e) {
                    element.click();
                    element.sendKeys(text);
                }

                String enteredValue = element.getAttribute("value");
                if (text.equals(enteredValue)) {
                    return; // Success
                }

            } catch (Exception e) {
                System.out.println("Text entry attempt " + (attempt + 1) + " failed: " + e.getMessage());
                if (attempt == MAX_RETRIES - 1) {
                    throw new RuntimeException("Failed to enter text after " + MAX_RETRIES + " attempts");
                }
                Thread.sleep(500);
            }
        }
    }

    private void completeNewCardFlow() throws InterruptedException {
        Thread.sleep(1500);

        WebElement newCardButton = wait.until(ExpectedConditions.elementToBeClickable(createNewCardBtn));
        newCardButton.click();

        Thread.sleep(1500);

        WebElement backButton = wait.until(ExpectedConditions.elementToBeClickable(backBtn));
        backButton.click();

        handleAlert();
    }

    // Main flow methods
    public void createSingleCard() throws InterruptedException {
        try {
            System.out.println("Starting single card creation...");
            selectAddressAndSave();
            registerParivarCard();
            completeNewCardFlow();
            System.out.println("Single card creation completed successfully");
        } catch (Exception e) {
            System.err.println("Failed to create single card: " + e.getMessage());
            throw e;
        }
    }

    public void createNCards(int n) {
        int successCount = 0;
        int failCount = 0;

        for (int i = 0; i < n; i++) {
            try {
                System.out.println("Creating card " + (i + 1) + " of " + n);
                createSingleCard();
                successCount++;
                Thread.sleep(1000);
            } catch (Exception e) {
                failCount++;
                System.err.println("Failed to create card " + (i + 1) + ": " + e.getMessage());

                try {
                    // Simple recovery - just refresh page
                    driver.navigate().refresh();
                    Thread.sleep(2000);
                    clickStartDay(); // Restart the flow
                } catch (Exception recoveryException) {
                    System.err.println("Recovery failed, stopping execution");
                    break;
                }
            }
        }

        System.out.println("Card creation summary - Success: " + successCount + ", Failed: " + failCount);
    }

    // Helper methods
    private void scrollIntoView(WebElement element) {
        try {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'}); window.scrollBy(0, -100);",
                    element
            );
            Thread.sleep(300);
        } catch (Exception e) {
            System.out.println("Scroll failed: " + e.getMessage());
        }
    }

    private void handleAlert() {
        try {
            WebDriverWait alertWait = new WebDriverWait(driver, Duration.ofSeconds(5));
            alertWait.until(ExpectedConditions.alertIsPresent());
            Alert alert = driver.switchTo().alert();
            System.out.println("Alert: " + alert.getText());
            alert.accept();
            Thread.sleep(300);
        } catch (Exception e) {
            // No alert present, continue
        }
    }

    private String generateValidCardNumber() {
        int[] prefixes = {5, 3, 2};
        int prefix = prefixes[random.nextInt(prefixes.length)];
        return prefix + String.format("%07d", random.nextInt(10000000));
    }

    private String generatePhoneNumber() {
        String[] prefixes = {"90", "91", "92", "93", "94", "95", "96", "97", "98", "99"};
        String prefix = prefixes[random.nextInt(prefixes.length)];
        return prefix + String.format("%08d", random.nextInt(100000000));
    }

    private String randomIndianName() {
        String[] firstNames = {
                "Aarav", "Vivaan", "Aditya", "Arjun", "Reyansh", "Ayaan", "Krishna", "Ishaan",
                "Ananya", "Diya", "Isha", "Avni", "Saanvi", "Kavya", "Priya", "Meera"
        };

        String[] lastNames = {
                "Sharma", "Verma", "Singh", "Kumar", "Gupta", "Agarwal", "Mishra", "Jain"
        };

        String firstName = firstNames[random.nextInt(firstNames.length)];
        String lastName = lastNames[random.nextInt(lastNames.length)];

        return firstName + " " + lastName;
    }
}