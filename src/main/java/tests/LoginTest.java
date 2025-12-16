package tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import pages.LoginPage;
import utils.LogAggregator;

import java.time.LocalDateTime;

public class LoginTest {

    public static void main(String[] args) throws InterruptedException {
        LogAggregator aggregator = new LogAggregator();

        WebDriverManager.chromedriver().setup();
        WebDriver driver = new ChromeDriver();
        driver.get("https://www.facebook.com");

        String[][] credentials = {
                {"correct_user@example.com", "correct_password", "normal"},
                {"wrong_user@example.com", "wrong_password", "normal"},
                {"locked_user@example.com", "any_password", "locked"}
        };

        LoginPage loginPage = new LoginPage(driver);

        for (String[] cred : credentials) {
            String username = cred[0];
            String password = cred[1];
            String type = cred[2];

            aggregator.addLog(LocalDateTime.now(), "INFO",
                    "Attempting login for: " + username);

            loginPage.enterUsername(username);
            loginPage.enterPassword(password);
            loginPage.clickLogin();
            Thread.sleep(2000);

            boolean errorDisplayed = !driver.findElements(By.cssSelector("div._9ay7")).isEmpty();

            if (errorDisplayed) {
                if ("locked".equals(type)) {
                    aggregator.addLog(LocalDateTime.now(), "WARN",
                            "Account locked for user: " + username);
                } else {
                    aggregator.addLog(LocalDateTime.now(), "ERROR",
                            "Login failed for user: " + username);
                }
            } else {
                aggregator.addLog(LocalDateTime.now(), "INFO",
                        "Login successful for user: " + username);
            }

            driver.navigate().refresh();
            Thread.sleep(1000);
        }

        aggregator.printSummary();

        aggregator.exportToCSV("login_test_logs.csv");

        driver.quit();
    }
}
