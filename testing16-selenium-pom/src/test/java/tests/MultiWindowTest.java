package tests;

import io.qameta.allure.*;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.DashboardPage;
import pages.LoginPage;
import utils.ConfigReader;

@Epic("OrangeHRM web")
@Feature("Multi window handling")
public class MultiWindowTest extends BaseTest {

    @Story("Open new tab")
    @Severity(SeverityLevel.NORMAL)
    @Description("Click link footer 'OrangeHRM, Inc' -> mo tab moi -> chuyen qua lai giua 2 tab")
    @Test(description = "Test switch between 2 browser tabs")
    public void testSwitchToNewTabAndBack() throws InterruptedException {
//        lay lai WebDriver dang chay cua test case nay (da duoc BaseTest khoi tao san)
        WebDriver driver = getDriver();

//        khoi tao LoginPage de thao tac man hinh dang nhap
        LoginPage loginPage = new LoginPage(driver, getWait());
//        dang nhap bang tai khoan lay tu file config.properties
        loginPage.login(ConfigReader.get("admin.username"), ConfigReader.get("admin.password"));
//        luu lai "handle" (ma dinh danh duy nhat) cua tab GOC -> dung de quay lai sau nay
        String originalTab = driver.getWindowHandle();

//        khoi tao DashboardPage roi click ngay vao link footer "OrangeHRM, Inc"
//        vi link nay co target="_blank" nen trinh duyet se tu dong mo ra 1 TAB MOI
        new DashboardPage(driver, getWait()).clickFooterOrangeHrmLink();

//        cho (poll lien tuc) den khi driver dem duoc du 2 tab dang mo
//        -> nghia la tab moi da thuc su duoc mo xong, chua chac da load xong noi dung
        getWait().until(d -> d.getWindowHandles().size() == 2);

//        lay tat ca handle dang co (dang co dung 2 handle: tab goc + tab moi)
        String newTab = driver.getWindowHandles().stream()
//                loai bo handle cua tab GOC ra khoi danh sach
                .filter(handle -> !handle.equals(originalTab))
//                lay phan tu con lai dau tien -> chinh la handle cua tab MOI
                .findFirst()
//                neu khong tim thay (truong hop khong the xay ra) thi nem exception luon
                .orElseThrow();

//        chuyen quyen dieu khien cua driver tu tab goc sang tab moi
        driver.switchTo().window(newTab);
//        cho den khi URL cua tab moi thuc su chua "orangehrm.com" (tab da load xong)
        getWait().until(d -> d.getCurrentUrl().contains("orangehrm.com"));
//        kiem tra: tab moi phai dung la trang orangehrm.com (trang chinh thuc cua OrangeHRM)
        Assert.assertTrue(driver.getCurrentUrl().contains("orangehrm.com"),
                "Tab moi khong mo dung trang orangehrm.com");

//        dong tab hien tai (chinh la tab moi) -> driver.close() CHI dong 1 tab dang dieu khien,
//        khac voi driver.quit() la dong toan bo trinh duyet
        driver.close();
//        chuyen driver quay lai dieu khien tab GOC (dung handle da luu tu dau test)
        driver.switchTo().window(originalTab);

//        kiem tra sau khi quay lai, van dang o dung he thong demo (chua bi mat trang/session)
//        luu y: domain he thong demo la "orangehrmlive.com", KHAC voi "orangehrm.com" o buoc tren
//        (2 domain khac nhau) nen phai kiem tra dung chuoi, khong dung lai dieu kien cu
        Assert.assertTrue(driver.getCurrentUrl().contains("orangehrmlive.com"),
                "Khong quay lai duoc tab goc");
    }
}
