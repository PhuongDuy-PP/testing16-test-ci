package tests;

import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.EmployeeListPage;
import pages.LoginPage;

import java.util.List;

@Epic("OrangeHRM web")
@Feature("PIM - Employee list")
public class EmployeeListTest extends BaseTest {
    private EmployeeListPage employeeListPage;

    @BeforeMethod
    public void loginAndOpenEmployeeList() throws InterruptedException {
//        dang nhap truoc, vi trang Employee List yeu cau da login moi vao duoc
        LoginPage loginPage = new LoginPage(getDriver(), getWait());
        loginPage.login("Admin", "admin123");

//        khoi tao EmployeeListPage roi mo trang danh sach nhan vien (PIM > Employee List)
        employeeListPage = new EmployeeListPage(getDriver(), getWait());
        employeeListPage.open();
    }

    @Story("Sort employee list")
    @Severity(SeverityLevel.NORMAL)
    @Description("Sap xep bang nhan vien theo cot Id tang dan, kiem tra thu tu hien thi dung")
    @Test(description = "Test sort employee list by Id ascending")
    public void testSortByIdAscending() {
//        click icon sort cua cot Id -> chon "Ascending" -> bang tu sap xep lai theo Id tang dan
        employeeListPage.sortByIdAscending();

//        chi lay 5 dong dau tren bang de kiem tra cho nhanh, khong can kiem tra het ca bang
        List<String> ids = employeeListPage.getDisplayedIds(5);

//        duyet qua tung cap phan tu LIEN TIEP nhau trong danh sach (0-1, 1-2, 2-3, 3-4)
//        chay den ids.size() - 1 vi phan tu cuoi cung khong co "phan tu ke tiep" de so sanh
        for (int i = 0; i < ids.size() - 1; i++) {
//            current: phan tu dung TRUOC trong danh sach dang hien thi
            String current = ids.get(i);
//            next: phan tu dung NGAY SAU current
            String next = ids.get(i + 1);

//            compareTo() so sanh 2 chuoi theo tu dien: tra ve <= 0 neu current dung truoc
//            hoac bang next -> dung neu danh sach da duoc sap xep TANG DAN
            Assert.assertTrue(
                    current.compareTo(next) <= 0,
//                    thong bao loi ro rang: chi ra dung cap gia tri nao bi sai thu tu
                    String.format("Danh sach chua duoc sap xep dung: '%s' phai dung truoc '%s'", current, next)
            );
        }
    }
}
