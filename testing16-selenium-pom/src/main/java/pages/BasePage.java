package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class BasePage {
    protected WebDriver driver;
    protected WebDriverWait wait;
    protected JavascriptExecutor js;

//    link "OrangeHRM, Inc" nằm ở footer, xuất hiện ở HẦU HẾT các trang (kể cả trang Login),
//    có target="_blank" nên click vào sẽ mở ra 1 TAB MỚI thay vì chuyển trang tab hiện tại
    private static final By FOOTER_ORANGEHRM_LINK = By.linkText("OrangeHRM, Inc");

    public BasePage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
        this.js = (JavascriptExecutor) driver;
    }

//    click vào link footer -> trình duyệt sẽ tự mở tab mới (do target="_blank")
    public void clickFooterOrangeHrmLink() {
//        footer được render sau khi trang load xong (không có ngay lập tức) nên phải chờ
//        tường minh (explicit wait) thay vì findElement() ngay, tránh NoSuchElementException
        WebElement footerLink = wait.until(ExpectedConditions.elementToBeClickable(FOOTER_ORANGEHRM_LINK));
        highlight(footerLink);
        footerLink.click();
    }

//    function hightlight, unhightlight
    public void highlight(WebElement element) {
        js.executeScript("arguments[0].style.border='2px solid red';", element);
        js.executeScript("arguments[0].style.backgroundColor='yellow';", element);
    }

    public void unhighlight(WebElement element) {
        try{
            js.executeScript("arguments[0].style.border='';", element);
            js.executeScript("arguments[0].style.backgroundColor='';", element);
        } catch (Exception e) {

        }
    }
}
