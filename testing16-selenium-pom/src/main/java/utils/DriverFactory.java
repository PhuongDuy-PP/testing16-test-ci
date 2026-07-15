package utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.util.HashMap;
import java.util.Map;

public class DriverFactory {
    public static WebDriver createDriver(String browser, String deviceName) {
//        trường hợp không truyền tên browser hay device thì setup giá trị mặc định
        if (browser == null || browser.isEmpty()) {
            browser = "chrome";
        }

//        đọc config "headless" (config.properties, override được bằng -Dheadless=true).
//        Runner của GitHub Actions không có màn hình nên bắt buộc phải bật headless ở CI,
//        trong khi ở máy dev vẫn muốn nhìn thấy trình duyệt chạy nên để mặc định false.
        boolean isHeadless = ConfigReader.getBoolean("headless");

//        dùng switch-case
        switch (browser) {
            case "firefox":
                WebDriverManager.firefoxdriver().setup();

                FirefoxOptions firefoxOptions = new FirefoxOptions();
                if (isHeadless) {
//                    "-headless" là cờ chạy Firefox không giao diện
                    firefoxOptions.addArguments("-headless");
                } else {
                    firefoxOptions.addArguments("--start-maximized");
                }

                return new FirefoxDriver(firefoxOptions);
            case "edge":
                WebDriverManager.edgedriver().setup();

                EdgeOptions edgeOptions = new EdgeOptions();
                if (isHeadless) {
                    edgeOptions.addArguments("--headless=new", "--disable-gpu", "--window-size=1920,1080");
                } else {
                    edgeOptions.addArguments("--start-maximized");
                }

                return new EdgeDriver(edgeOptions);
            default:
                WebDriverManager.chromedriver().setup();

                ChromeOptions chromeOptions = new ChromeOptions();
                if (isHeadless) {
//                    "--headless=new" = chế độ headless đời mới của Chrome, ổn định hơn bản cũ.
//                    "--no-sandbox" + "--disable-dev-shm-usage": bắt buộc khi chạy trong container CI
//                    (runner GitHub Actions), tránh lỗi thiếu quyền / hết bộ nhớ /dev/shm.
                    chromeOptions.addArguments(
                            "--headless=new",
                            "--disable-gpu",
                            "--no-sandbox",
                            "--disable-dev-shm-usage",
                            "--window-size=1920,1080"
                    );
                }

                if (deviceName != null && !deviceName.isEmpty()) {
//                    chrome yêu cầu có 1 Map chứa key deviceName để bắt đầu giả lập
//                    device trên browser
                    Map<String, String> mobileEmulation = new HashMap<>();
                    mobileEmulation.put("deviceName", deviceName.trim());

                    chromeOptions.setExperimentalOption("mobileEmulation", mobileEmulation);
                } else if (!isHeadless) {
                    chromeOptions.addArguments("--start-maximized");
                }
                return new ChromeDriver(chromeOptions);
        }
    }
}
