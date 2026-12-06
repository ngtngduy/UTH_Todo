<p align="center">
  <img src="assets/logo.svg" width="108" height="108" alt="UTH Todo Logo" />
</p>

<h1 align="center">UTH Todo</h1>

<p align="center">
  <strong>Việc học, việc nhà — gọn gàng mỗi ngày</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.4.0-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Android-API%2024%2B-3DDC84?logo=android&logoColor=white" alt="Android API 24+" />
  <img src="https://img.shields.io/badge/Firebase-Auth-FFCA28?logo=firebase&logoColor=black" alt="Firebase Auth" />
</p>

Ứng dụng quản lý công việc cá nhân trên Android dành cho sinh viên (môn **Lập trình thiết bị di động – UTH**), được xây dựng hoàn toàn bằng **Kotlin** và **Jetpack Compose** theo kiến trúc **MVVM** với đầy đủ **10 màn hình**, hỗ trợ **Chế độ Sáng / Tối / Tự động**, **4 màu chủ đạo**, và đăng nhập **Google / Khách** qua **Firebase Authentication**.

---

## Tính năng nổi bật

- **Quản lý công việc đầy đủ (CRUD):** Thêm mới, chỉnh sửa, đánh dấu hoàn thành, xóa công việc (có xác nhận inline) và quản lý danh sách **việc nhỏ (subtasks)** với thanh tiến độ trực quan.
- **Phân loại & Tìm kiếm thông minh:** Chia công việc theo 2 nhóm **Học tập** và **Cuộc sống**, lọc theo nhóm, tìm kiếm không phân biệt hoa thường theo tên công việc và gắn nhãn **Gấp** cho việc ưu tiên cao.
- **Theo dõi tiến độ & Thống kê:** Thẻ tiến độ hôm nay dạng vòng tròn % kèm lời động viên theo mức hoàn thành, thống kê tổng quan (`Việc đã xong`, `Đang chờ`, `Hoàn thành`) và biểu đồ cột 7 ngày (`T2` → `CN`).
- **Tùy biến giao diện tức thì:** Chuyển đổi mượt mà giữa **Sáng / Tối / Tự động theo hệ thống** cùng **4 màu chủ đạo** (`Xanh dương`, `Xanh lá`, `Cam`, `Tím`), tự động lưu cục bộ qua `SharedPreferences`.
- **Xác thực Firebase & Google Sign-In:** Hỗ trợ đăng nhập Google qua Android **Credential Manager**, dùng thử không cần tài khoản (**Khách**), và liên kết tài khoản Khách sang Google ngay trong trang Hồ sơ.
- **Trung tâm Thông báo:** Danh sách thông báo với trạng thái chưa đọc/đã đọc đồng bộ trực tiếp với chấm đỏ trên màn hình Trang chủ và thanh điều hướng dưới.

---

## 10 Màn hình trong ứng dụng

| # | Màn hình | File nguồn | Mô tả chính |
|---|---|---|---|
| 1 | **Khởi động (Splash)** | `intro/SplashScreen.kt` | Logo vector UTH Todo hiệu ứng pop-in, thanh tiến trình vô định, tự chuyển sau 2 giây hoặc chạm để bỏ qua. |
| 2 | **Onboarding** | `intro/OnboardingScreen.kt` | 3 trang giới thiệu vuốt ngang (`HorizontalPager`), chấm phân trang bấm được, nút `Bỏ qua` và `Bắt đầu ngay`. |
| 3 | **Đăng nhập** | `LoginScreen.kt` | Đăng nhập bằng Google (`Tiếp tục với Google`) hoặc vào nhanh với chế độ `Dùng thử không cần tài khoản`. |
| 4 | **Trang chủ** | `HomeScreen.kt` | Lời chào & avatar chữ viết tắt, ngày thiết bị tiếng Việt, thẻ `Tiến độ hôm nay`, 2 thẻ nhóm `Học tập` / `Cuộc sống` và danh sách `Việc hôm nay`. |
| 5 | **Danh sách** | `TaskListScreen.kt` | Tổng số việc chưa xong, thanh tìm kiếm, chip lọc (`Tất cả`, `Học tập`, `Cuộc sống`), tách 2 mục `CẦN LÀM` và `ĐÃ XONG`. |
| 6 | **Thêm / Sửa việc** | `AddTaskScreen.kt` | Hỗ trợ cả 2 chế độ `Việc mới` và `Sửa công việc`: nhập tên, ghi chú, chọn nhóm, ngày (`Hôm nay`/`Ngày mai`/`Tuần này`), giờ (`TimePicker` 24h), bật/tắt nhắc nhở và mức ưu tiên. |
| 7 | **Chi tiết công việc** | `TaskDetailScreen.kt` | Hiển thị chip nhóm/ưu tiên/trạng thái, hạn chót, nhắc nhở, ghi chú (ẩn khi trống), thêm/sửa/xóa việc nhỏ trực tiếp, đánh dấu hoàn thành và xác nhận xóa. |
| 8 | **Thông báo** | `NotificationsScreen.kt` | Phân loại thông báo (`Sắp đến hạn`, `Đã quá hạn`, `Làm tốt lắm!`, `Nhắc việc`), bấm từng dòng hoặc `Đánh dấu đã đọc` tất cả. |
| 9 | **Cài đặt** | `SettingsScreen.kt` | 3 thẻ xem trước giao diện (`Sáng`/`Tối`/`Tự động`), chọn 4 màu chủ đạo, 3 công tắc thông báo (`Nhắc việc`, `Âm thanh`, `Tổng kết cuối ngày`) và thông tin ứng dụng. |
| 10 | **Hồ sơ** | `ProfileScreen.kt` | Thông tin tài khoản, nút `Liên kết Google` / badge đã liên kết, 3 thẻ thống kê, biểu đồ cột `Tuần này` và nút `Đăng xuất`. |

---

## Công nghệ sử dụng

- **Ngôn ngữ:** Kotlin (`2.4.0`)
- **UI Framework:** Jetpack Compose (BOM `2026.02.01`), Material 3, Material Icons Extended
- **Điều hướng:** Navigation Compose (`2.10.2`)
- **Quản lý trạng thái:** MVVM (`ViewModel`, `AndroidViewModel`, `StateFlow`, `collectAsStateWithLifecycle`)
- **Xác thực:** Firebase Authentication (Firebase BOM `35.1.0`) + Android Credential Manager (`1.5.0`) + Google Identity (`googleid`)
- **Lưu trữ cài đặt:** Android `SharedPreferences`
- **Kiểm thử:** JUnit 4
- **SDK:** `minSdk = 24`, `compileSdk = 37`, `targetSdk = 37`, Java 11

---

## Cấu trúc thư mục

```text
app/src/
├── main/
│   ├── AndroidManifest.xml
│   ├── java/com/example/uthtodo/
│   │   ├── MainActivity.kt              # Điểm khởi chạy & áp dụng UTHTodoTheme động
│   │   ├── AppNavigation.kt             # Điều hướng 10 màn hình & Toast overlay toàn cục
│   │   ├── GoogleAuth.kt                # Lấy Google ID Token qua Credential Manager
│   │   ├── TaskViewModel.kt             # StateFlow & CRUD công việc / việc nhỏ / thống kê
│   │   ├── UserViewModel.kt             # Trạng thái tài khoản, chữ viết tắt & lời chào
│   │   ├── NotificationViewModel.kt     # Quản lý danh sách & số lượng thông báo chưa đọc
│   │   ├── SettingsViewModel.kt         # Lưu & cập nhật theme, màu chủ đạo, cài đặt thông báo
│   │   ├── HomeScreen.kt                # Màn hình Trang chủ
│   │   ├── TaskListScreen.kt            # Màn hình Danh sách công việc
│   │   ├── AddTaskScreen.kt             # Màn hình Thêm mới / Sửa công việc
│   │   ├── TaskDetailScreen.kt          # Màn hình Chi tiết công việc
│   │   ├── NotificationsScreen.kt       # Màn hình Thông báo
│   │   ├── SettingsScreen.kt            # Màn hình Cài đặt
│   │   ├── ProfileScreen.kt             # Màn hình Hồ sơ cá nhân
│   │   ├── LoginScreen.kt               # Màn hình Đăng nhập
│   │   ├── intro/
│   │   │   ├── SplashScreen.kt          # Màn hình Khởi động
│   │   │   ├── OnboardingScreen.kt      # Màn hình Onboarding 3 trang
│   │   │   └── OnboardingPage.kt        # Dữ liệu các trang Onboarding
│   │   ├── model/
│   │   │   ├── Task.kt                  # Model Task, SubTask, DateHelper & dữ liệu mẫu
│   │   │   └── AppNotification.kt       # Model & dữ liệu mẫu thông báo
│   │   ├── components/
│   │   │   └── CommonUI.kt              # Logo vector, Bottom Bar, Checkbox, iOS Switch, Toast
│   │   └── ui/theme/
│   │       ├── Color.kt                 # Bảng màu Light/Dark & 4 AppAccent
│   │       ├── Theme.kt                 # UTHTodoTheme & LocalUthColors
│   │       └── Type.kt                  # Typography
│   └── res/
└── test/java/com/example/uthtodo/
    └── TaskViewModelTest.kt             # Unit test CRUD task, subtask, initials & notifications
```

---

## Hướng dẫn cài đặt và chạy dự án

### 1. Yêu cầu môi trường
- **Android Studio** (phiên bản hỗ trợ AGP `9.5.0` & Gradle `9.x`, kèm JBR 25)
- Thiết bị Android hoặc Emulator chạy **Android 7.0 (API 24)** trở lên

### 2. Clone và mở dự án
```bash
git clone https://github.com/ngtngduy/UTH_Todo.git
cd UTH_Todo
```
Mở thư mục `UTH_Todo` bằng **Android Studio**, đợi Gradle Sync hoàn tất và nhấn **Run** (`Shift + F10` / `Ctrl + R`).

### 3. Cấu hình Firebase (tùy chọn cho Google Sign-In)
- Đảm bảo tệp `app/google-services.json` khớp với project Firebase của bạn và đã bật **Google** + **Anonymous** trong *Firebase Console → Authentication → Sign-in method*.
- Cập nhật `default_web_client_id` trong `app/src/main/res/values/strings.xml` nếu dùng Firebase project khác.

### 4. Build & chạy Unit Test qua dòng lệnh
```bash
# Biên dịch Debug APK
./gradlew :app:assembleDebug

# Chạy bộ Unit Test
./gradlew :app:testDebugUnitTest
```
*(Nếu chạy ngoài Android Studio trên macOS, có thể trỏ `JAVA_HOME` tới JBR của Android Studio.)*

---

## Phiên bản

- **Phiên bản hiện tại:** `1.0`
- **Tác giả:** [ngtngduy](https://github.com/ngtngduy)
