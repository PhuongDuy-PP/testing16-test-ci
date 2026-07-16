package pages;

import io.qameta.allure.Allure;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;
import java.util.stream.Collectors;

public class EmployeeListPage extends BasePage {

//    cot dau tien la checkbox -> cot "Id" la columnheader thu 2 tren bang
//    icon sap xep (mui ten len-xuong) nam trong chinh header cua cot Id
    private static final By ID_COLUMN_SORT_ICON =
            By.xpath("(//div[@role='columnheader'])[2]//i[contains(@class,'oxd-table-header-sort-icon')]");

//    muc "Ascending" trong dropdown sap xep -> XPath duoc gioi han trong header cot Id
//    (moi cot co dropdown Ascending/Descending rieng) nen se KHONG bi nham sang cot khac
    private static final By ID_COLUMN_SORT_ASCENDING =
            By.xpath("(//div[@role='columnheader'])[2]//li[.//span[text()='Ascending']]");

//    tung dong du lieu (1 nhan vien) trong bang
    private static final By EMPLOYEE_ROWS = By.xpath("//div[@class='oxd-table-card']");

    public EmployeeListPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public void open() {
        Allure.step("Open employee list page", () -> {
//            dieu huong thang den URL trang PIM > Employee List
            driver.get("https://opensource-demo.orangehrmlive.com/web/index.php/pim/viewEmployeeList");
//            doi den khi bang co it nhat 1 dong du lieu thi moi coi la load xong
            wait.until(ExpectedConditions.visibilityOfElementLocated(EMPLOYEE_ROWS));
        });
    }

//    click icon sap xep cua cot Id, roi chon "Ascending" (tang dan)
    public void sortByIdAscending() {
        Allure.step("Sort employee list by Id ascending", () -> {
//            cho den khi icon sort cua cot Id co the click duoc
            WebElement sortIcon = wait.until(ExpectedConditions.elementToBeClickable(ID_COLUMN_SORT_ICON));
//            to mau vien do + nen vang de de theo doi khi xem lai screenshot/video
            highlight(sortIcon);
//            click lan 1: mo dropdown gom 2 lua chon Ascending/Descending
            sortIcon.click();

//            cho den khi muc "Ascending" trong dropdown vua mo co the click duoc
            WebElement ascendingOption = wait.until(ExpectedConditions.elementToBeClickable(ID_COLUMN_SORT_ASCENDING));
//            click lan 2: chon Ascending -> bang se tu goi API va sap xep lai du lieu
            ascendingOption.click();
        });
    }

//    lay danh sach gia tri cot Id dang hien tren bang (chi lay "limit" dong dau de test nhanh)
    public List<String> getDisplayedIds(int limit) {
        return Allure.step("Get displayed employee Ids", () -> {
//            tim tat ca cac dong (moi dong la 1 nhan vien) dang hien thi tren bang
            List<WebElement> rows = driver.findElements(EMPLOYEE_ROWS);

//            bien danh sach WebElement (rows) thanh 1 luong (stream) de xu ly tuan tu
            return rows.stream()
//                    chi lay so luong dong dau tien theo tham so "limit", bo qua cac dong con lai
                    .limit(limit)
//                    voi MOI dong (row) trong stream, bien no thanh 1 chuoi String (chinh la gia tri Id):
//                    - row.findElements(...) : tim tat ca o (cell) co role="cell" NAM TRONG dong nay
//                    - trong 1 dong: cell[0] la o checkbox, cell[1] moi la o chua gia tri Id
//                    - .get(1) : lay dung o thu 2 (index 1) trong danh sach cell tim duoc
//                    - .getText() : doc noi dung chu hien thi cua o do (vi du: "0571")
                    .map(row -> row.findElements(By.xpath(".//div[@role='cell']")).get(1).getText())
//                    gom tat ca ket qua .map() o tren lai thanh 1 List<String> de tra ve
                    .collect(Collectors.toList());
        });
    }
}
