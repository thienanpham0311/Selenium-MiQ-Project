# PROJECT_CONTEXT — MiQ

Cập nhật: 2026-12-01 (Asia/Bangkok). Tài liệu bàn giao dựa trên source hiện tại và lịch sử làm việc đã xác nhận. Chưa có file context cũ tại thời điểm tạo. Không ghi thông tin đăng nhập hay bí mật vào tài liệu này.

## 1. Mục tiêu và môi trường

- Người dùng đang học Java Selenium ở mức junior, xây framework kiểm thử UI cho ứng dụng quản lý bán hàng (ảnh giao diện hiển thị BookMQ).
- Workspace: `C:/Users/Admin/IdeaProjects/MiQ`, Windows, PowerShell, IntelliJ IDEA.
- Maven project; Java source/target 21, UTF-8. Dependencies trong pom.xml: Selenium 4.21.0, TestNG 7.9.0, Apache POI 5.4.1, Commons IO 2.18.0, ExtentReports 5.1.2.
- Lần gọi Maven trước trong shell của AI không tìm thấy lệnh `mvn`. Người dùng chạy/debug test trong IDE. Không kết luận test pass nếu chưa có kết quả chạy mới.

## 2. Cấu trúc framework

```text
pom.xml
src/test/java/
  base/       BasePage, BaseTest
  config/     ConfigReader
  pages/      LoginPage, OverviewHomePage, ProductPage
  flows/      LoginFlowAutomation
  tests/      LoginTest, EditProductPrice, CreateProductTest
  data/       LoginDataProvider
  utils/      ExcelReader, ExtentManager, ScreenShotUtil
  listeners/  TestListener
  retry/      Retry
src/test/resources/config.properties
reports/ExtentReport.html
screenshots/
target/test-classes/
```

Thiết kế Page Object: BasePage chứa thao tác dùng chung; page con chứa locator và thao tác nghiệp vụ; test ghép luồng và assertion. LoginFlowAutomation gom thao tác đăng nhập. Source framework hiện nằm trong src/test/java.

## 3. Coding style và cách hỗ trợ người học

- Ưu tiên code đơn giản, tuần tự, rành mạch; mỗi hàm có nhiệm vụ rõ ràng. Tránh stream/lambda hoặc abstraction khi chưa cần; giải thích nếu phải dùng.
- Người dùng thích đặt hàm được gọi ở phía trên hàm gọi nó để dễ đọc/copy, dù Java không bắt buộc thứ tự.
- Tái sử dụng click/type/getAttribute/wait trong BasePage từ page con. Constructor page nhận WebDriver và gọi super(driver).
- Class dùng PascalCase; method/biến camelCase; tên hiện trộn tiếng Anh và tiếng Việt không dấu. Locator thường private final By; một số locator cũ chưa final. Formatting hiện chưa đồng nhất, không tự suy diễn có formatter bắt buộc.
- Người dùng yêu cầu bỏ try/finally trong luồng khôi phục giá để dễ học. Hệ quả đã giải thích: assertion fail sẽ dừng trước bước khôi phục.
- Không tự thay getCost/getPrice sang getDomProperty: người dùng đã chọn giữ getAttribute.
- Dùng selector theo name/aria-label/text; tránh ID có hậu tố động và chuỗi class sinh tự động dài. XPath normalize-space để khớp text; class token matching cho class ổn định.
- Khi sửa bug, xem report và screenshot mới nhất trước; không tăng timeout hoặc bỏ assertion để che lỗi chưa rõ nguyên nhân.

## 4. Các class/helper hiện có

### BasePage

Giữ protected driver và WebDriverWait mặc định 10 giây.

- click(By), type(By,String): type clear trước rồi sendKeys.
- getText(By), find(By), getAttribute(By,String), getDomProperty(By,String).
- hover(By): Actions.moveToElement(...).perform().
- switchToFrame(By), switchToDefault().
- waitForVisible(By), waitForClickable(By), waitForInvisible(By): ExpectedConditions.
- isDisplayed(By): chờ visible rồi kiểm tra, catch Exception trả false; có thể mất tối đa thời gian wait, không phải kiểm tra tức thời.

### BaseTest

- public static WebDriver driver, report dùng chung, protected ExtentTest test.
- @BeforeMethod setUp(Method): tạo report entry, ChromeDriver Guest Mode, maximize.
- @AfterMethod tearDown(ITestResult): chụp PASS/FAIL, ghi report, quit driver, flush.
- Mỗi test có phiên browser mới. Driver static hiện không được thiết kế riêng cho chạy song song.

### ConfigReader và login

- ConfigReader load src/test/resources/config.properties; getProperty(key), getBaseUrl() lấy URL theo env.
- Test sản phẩm đọc env rồi lấy khóa `<env>.admin.username` và `<env>.admin.password`; không hardcode giá trị tài khoản trong test.
- LoginPage: setAccount, setPassword, clickDnQly, clickDnPOS, getLoginFailedMessage.
- LoginFlowAutomation(OverviewHomePage,LoginPage): login(username,password) nhập account/password rồi click đăng nhập quản lý; loginUsingData gọi lại login. Bản thân login chưa chờ trang tổng quan sẵn sàng.
- LoginDataProvider.loginData(): một case hợp lệ đọc dev admin từ config và các case không hợp lệ; hiện chưa chuyển provider này sang env động.
- LoginTest dùng data provider và Retry; assert tên tài khoản khi login hợp lệ, thông báo lỗi khi không hợp lệ.

### OverviewHomePage

- clickAvatar(), getAccountName(): lấy dòng đầu tiên của account-name.
- clickMenuDanhSachHangHoa(): chờ menu Hàng hóa tối đa 30 giây, lặp hover trong wait đến khi submenu visible, chờ clickable rồi click.
- Submenu locator dùng class token reference-menu-label và text Danh sách hàng hóa.

### ProductPage

- clickThemHangHoa(): nút type=button, data-primary=true, text Thêm hàng hóa.
- clickProductSiuDenMan14Pro(): button.record-toggle tên chính xác siu đen màn 14pro.
- clickChinhSua(): trong record-preview-actions, tìm các nút Chỉnh sửa và chọn nút displayed/enabled bằng stream trong wait. Đây là đoạn phức tạp đã có để tránh bắt nút ẩn; chưa chứng minh chắc chắn nguyên nhân timeout cũ là nút trùng.
- openProductForEditing(): nếu aria-expanded của sản phẩm cố định chưa true thì mở; sau đó clickChinhSua và chờ input giá vốn.
- setProductName(String), setStock(String), getProductName(), getCost(), getPrice(). Input theo name=name/cost/price/stock; getter đọc attribute value.
- editPrices(String cost,String price): chờ rồi type vào hai ô.
- recordOriginalPrices(): lưu getCost/getPrice vào private String originalCost/originalPrice.
- getOriginalCost(), getOriginalPrice(): trả giá đã lưu, không đọc lại UI.
- restoreOriginalPrices(): gọi editPrices với giá gốc, chưa tự lưu.
- saveInformation(): click submit Lưu thông tin rồi chờ inputCost invisible.
- searchProduct(String): nhập input aria-label Tìm tên hàng, mã sản phẩm... rồi Keys.ENTER.
- clickEditProduct(String): click button có aria-label Sửa + tên, chờ inputName.
- clickDeleteProduct(String): click button aria-label Xóa + tên, chờ nút xác nhận.
- cancelDeleteProduct(): click Hủy, chờ nút xác nhận biến mất.
- confirmDeleteProduct(): click nút Xóa hàng không có aria-label (phân biệt với nút trên dòng).
- isProductDisplayed(String): kiểm tra nút Sửa + tên bằng helper isDisplayed.
- getDeleteSuccessMessage(): chờ và đọc span có đúng nội dung Đã đưa hàng vào mục Đã xóa trong div.toast[role=status].
- waitForProductDeleted đã được bỏ; test hiện dùng toast làm tiêu chí xác nhận xóa theo yêu cầu người dùng.

### Helpers khác

- ExcelReader.readExcel(filePath,sheetName): bỏ header, format cell thành String, trả Object[][]. Overload có scenario lọc cột đầu không phân biệt hoa thường và bỏ cột Scenario.
- ExtentManager.getReporter(): singleton ExtentReports, ghi reports/ExtentReport.html.
- ScreenShotUtil.takeScreenshot(driver,testName): ghi PNG có timestamp trong screenshots, trả đường dẫn.
- TestListener.onTestFailure(): chụp screenshot qua BaseTest.driver. Chưa xác nhận listener được đăng ký khi chạy.
- Retry.retry(ITestResult): tối đa 2 lần retry; LoginTest có gắn retryAnalyzer. Test sản phẩm hiện không gắn retry.

## 5. Luồng test hiện tại

### EditProductPrice.testOpenDanhSachHangHoa

Login bằng config theo env → mở danh sách → mở sản phẩm siu đen màn 14pro → record giá gốc, ghi report → đổi vốn 15000/bán 20000 → lưu → mở lại assert → restoreOriginalPrices → lưu → mở lại assert giá gốc.

Không có finally: nếu fail trước restore thì dữ liệu có thể chưa được khôi phục.

### CreateProductTest.testCreateEditAndDeleteProductSuccessfully

1. Login và mở danh sách, click Thêm hàng hóa.
2. Tạo Điều Hoà Sharp 1HP Inverter, vốn 4200000, bán 7000000, tồn 50; lưu.
3. Search tên + Enter, mở sửa theo aria-label, assert tên và hai giá đã tạo.
4. Đổi tên thành Điều Hoà Sharp 1HP Inverter [Edited], vốn 4300000, bán 7100000; lưu. Hai giá mới do AI chọn và đã triển khai; không phải con số người dùng chỉ định ban đầu.
5. Search tên mới, mở sửa, assert tên và hai giá; saveInformation để đóng form.
6. Search tên mới, click xóa → Hủy → assert sản phẩm còn.
7. Click xóa → xác nhận → assert toast Đã đưa hàng vào mục Đã xóa.

Toàn bộ tạo/sửa/xóa qua UI; người dùng yêu cầu không import hoặc SQL patch. Chưa assert tồn kho sau khi tạo. Tên sản phẩm cố định, chưa có mã hàng riêng để theo dõi chính xác bản ghi qua mọi bước.

## 6. Kiến thức đã trao đổi và thực hành

- Kế thừa BasePage, constructor super(driver), tái sử dụng helper ở page con; chia page/flow/test.
- Gán giá trị vào biến khác với getter public để test đọc private field; public String là hàm trả chuỗi, không phải khai báo biến public.
- Selenium đọc value của input thành String kể cả type=number; sendKeys nhận chuỗi. Chỉ cần parseInt khi tính toán, luồng lưu/điền lại không cần int/float.
- getText cho chữ hiển thị; getDomProperty đọc property hiện tại; getAttribute của Selenium có thể đọc property trước rồi attribute. Đã thêm wrapper getDomProperty vào BasePage để dùng khi cần.
- Java cho phép gọi hàm khai báo phía dưới; người dùng thích đặt phía trên để học.
- Assertion message là mô tả lỗi tùy chọn. Assertion fail dừng test.
- Explicit wait chờ điều kiện visible/clickable/invisible; implicit wait chủ yếu tác động tìm element chưa có, không thay thế chờ element biến mất.
- Search + Enter, đọc lại dữ liệu sau lưu, khôi phục dữ liệu cũ, popup xác nhận Hủy/xóa thật và toast ngắn hạn.

## 7. Vấn đề và xử lý đã thực hiện

- Timeout menu Hàng hóa 10 giây: screenshot cho thấy trang còn loading; thêm wait riêng 30 giây. Chưa phải bằng chứng mọi lỗi loading đã hết.
- Timeout submenu: screenshot có trang tổng quan nhưng submenu đóng; chuyển sang hover lại trong wait, locator class token thay vì so toàn bộ class.
- Timeout nút Chỉnh sửa: scope vào record-preview-actions và chọn nút visible/enabled. Không khẳng định nguyên nhân nút ẩn nếu chưa có DOM xác nhận.
- Chờ sản phẩm biến mất sau xóa bị timeout: screenshot vẫn còn một sản phẩm cùng tên. Chưa xác nhận do xóa lỗi hay dữ liệu trùng từ lần chạy trước; không kết luận nguyên nhân.
- HTML mobile-bottom-nav người dùng cung cấp ban đầu là navigation, không phải toast. Sau đó đã cung cấp đúng div.toast role=status.
- Lần fail tiếp theo có AssertionError: mong Đã đưa hàng vào mục Đã xóa nhưng nhận Đã lưu thành công. Nguyên nhân xác nhận: locator toast quá rộng đọc thông báo lưu từ bước trước.
- Sửa mới nhất: deleteSuccessMessage khớp chính xác span Đã đưa hàng vào mục Đã xóa, chờ visible rồi đọc. Chưa có kết quả chạy mới xác nhận bản sửa này pass.

## 8. Trạng thái và việc tiếp theo

- Đã triển khai luồng sửa/khôi phục giá và luồng tạo → sửa → hủy xóa → xóa bằng UI.
- Trạng thái xác nhận gần nhất: test create/edit/delete đã fail do đọc nhầm toast; đã sửa locator, CHƯA xác nhận pass sau sửa. Không coi tên method Successfully là chứng cứ test thành công.
- Bước tiếp theo: chạy lại CreateProductTest trong môi trường có Java/Chrome/TestNG; nếu fail đọc report và screenshot có timestamp mới nhất, tránh dùng report cũ.
- Nếu còn vấn đề xóa: xác nhận đúng bản ghi vừa tạo, dữ liệu trùng và kết quả xóa thực tế. Toast hiện chỉ xác nhận ứng dụng báo thành công, không chứng minh mọi bản ghi cùng tên đã biến mất.
- Có thể trao đổi với người dùng về tên test duy nhất/mã sản phẩm để tránh trùng; chưa tự đổi tên cố định họ yêu cầu hoặc tự xóa các dữ liệu cũ.
- Chưa xác nhận chạy Maven từ shell AI; cần kiểm tra công cụ nếu muốn chạy tự động. Không tự chạy test tạo/xóa dữ liệu nhiều lần khi chưa xem dữ liệu và kết quả.
- Giữ cách giải thích và code phù hợp junior; không tự thêm finally trở lại hay thay toàn bộ framework khi chỉ sửa một bước.

## 9. Quy tắc cập nhật context

Giữ quyết định và lịch sử lỗi quan trọng; phân biệt đã triển khai với đã chạy pass và giả thuyết với nguyên nhân xác nhận. Không sao chép nội dung config.properties, giá trị mật khẩu, token, API key hoặc credential trong data provider vào tài liệu. Chỉ cập nhật tài liệu khi được yêu cầu; không chỉnh source trong tác vụ cập nhật context này.
