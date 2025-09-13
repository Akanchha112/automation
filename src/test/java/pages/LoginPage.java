package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class LoginPage {
    private WebDriver driver;
    private WebDriverWait wait;
    // TODO: replace locators with real ones
    private By phoneInput = By.xpath("//*[@id=\"phoneNumber\"]");
    private By sendOtpBtn = By.xpath("//*[@id=\"root\"]/div/div[2]/span/span/span/div[1]/div[2]/div[2]/div[1]/div/div[2]/div/div/div/div/div/div/div/div/div[2]/form/div/span/button");
    private By otpInput = By.xpath("//*[@id=\"otp\"]");
    private By submitBtn = By.xpath("//*[@id=\"root\"]/div/div[2]/span/span/span/div[1]/div[2]/div[2]/div[1]/div/div[2]/div/div/div/div/div/div/div/div/div[2]/form/div/span/button");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    public void enterPhone(String phone) {
//        wait.until(ExpectedConditions.urlContains("https://classy-bienenstitch-d3b2a9.netlify.app/auth/login"));
//        this.wait.until(ExpectedConditions.visibilityOfElementLocated(phoneInput));
        driver.findElement(phoneInput).clear();
        driver.findElement(phoneInput).sendKeys(phone);
    }

    public void clickSendOtp() {
        driver.findElement(sendOtpBtn).click();
    }

    public void enterOtp(String otp) {
        driver.findElement(otpInput).clear();
        driver.findElement(otpInput).sendKeys(otp);
    }

    public void clickLogin() {
        driver.findElement(submitBtn).click();
    }

    public void loginWithPhoneAndFixedOtp(String phone, String fixedOtp) {
        enterPhone(phone);
        clickSendOtp();
        enterOtp(fixedOtp);
        clickLogin();
    }
}
