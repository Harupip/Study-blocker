# Screen Integration Note

Ghi chú này đối chiếu design Stitch của `Home Dashboard` với code hiện tại trong repo để biết:

- phần nào đã có code và có thể gắn từ Home Dashboard
- phần nào đã có logic nhưng chưa có UI
- phần nào mới chỉ có design, chưa có route hoặc màn tương ứng

Phạm vi kiểm tra: không sửa code, chỉ rà soát và note lại.

## 1. Home Dashboard trong Stitch đang muốn có gì

Từ export `stitch_exports/14546046670564786912/screens/home-dashboard.html`, màn `Home Dashboard` đang có các khối chính:

- Header app + tagline `One intentional unlock at a time`
- Focus Summary Card
  - `Blocks Active`
  - `Successful Unlocks`
  - `Day Streak`
  - badge `Level 4`
- Quick Actions
  - `Lock Apps`
  - `Study Sets`
- `Currently Blocked`
  - danh sách app đang bị chặn
  - nút `Edit`
- Bottom navigation
  - `Home`
  - `Apps`
  - `Study`
  - `Analytics`
  - `Settings`

## 2. Những gì code hiện tại đã có và có thể nối từ Home Dashboard

### 2.1 Route và màn đã có sẵn

Code hiện có các route chính trong `app/src/main/java/com/studytounlock/core/navigation/NavRoutes.kt`:

- `onboarding`
- `dashboard`
- `app_picker`
- `study_sets`
- `settings`

UI shell đang được dựng trong `app/src/main/java/com/studytounlock/ui/MainApp.kt`.

Các màn hiện có:

- `OnboardingScreen`
- `DashboardScreen`
- `AppPickerScreen`
- `StudySetsScreen`
- `SettingsScreen`
- `LockActivity` là flow riêng khi chặn app

### 2.2 Các nút/khối từ Home Dashboard có thể nối ngay

#### `Lock Apps`

Có thể nối sang `NavRoutes.APP_PICKER`.

Lý do:

- `AppPickerScreen` đã có
- `MainViewModel.toggleBlockedApp()` đã xử lý bật/tắt app bị chặn
- khi bật block, app sẽ lưu vào `blocked_apps`

Kết luận:

- CTA `Lock Apps` từ Home Dashboard có thể gắn trực tiếp sang màn `Apps`

#### `Study Sets`

Có thể nối sang `NavRoutes.STUDY_SETS`.

Lý do:

- `StudySetsScreen` đã có
- `MainViewModel.addQuestionSet()` đã tạo set mới
- `StudyContentRepository.ensureSeedData()` đã seed dữ liệu mẫu

Kết luận:

- CTA `Study Sets` từ Home Dashboard có thể gắn trực tiếp sang màn `Study`

#### `Currently Blocked` > `Edit`

Có thể nối sang `NavRoutes.APP_PICKER`.

Lý do:

- màn `Apps` hiện là nơi duy nhất để quản lý app nào đang block

Kết luận:

- nút `Edit` nên đi về `Apps`

#### Bottom navigation

Hiện code đã có 4 tab:

- `Dashboard`
- `Apps`
- `Study`
- `Settings`

Kết luận:

- `Home`, `Apps`, `Study`, `Settings` đã có hướng nối rõ ràng
- `Analytics` chưa có route và chưa có screen riêng

## 3. Những phần Home Dashboard đã có data nhưng UI hiện tại chưa lên đúng design

### 3.1 Focus Summary Card

Code hiện đã có dữ liệu tổng hợp ở:

- `MainViewModel.uiState.dashboardSummary`
- `AnalyticsRepository.buildSummary()`

Dữ liệu hiện có:

- `totalBlockedAttempts`
- `passedReviews`
- `failedReviews`
- `totalMinutesUnlocked`
- `mostBlockedApps`

UI `DashboardScreen` hiện đang render:

- Blocked attempts
- Passed reviews
- Failed reviews
- Minutes unlocked
- Most blocked apps

So với design Stitch, phần này chưa khớp hoàn toàn:

- design muốn `Blocks Active`
- design muốn `Successful Unlocks`
- design muốn `Day Streak`
- design có badge `Level`

Trạng thái:

- đã có data cho một phần summary
- chưa có data cho `Day Streak`
- chưa có data cho `Level`
- metric hiện tại đang render theo kiểu MVP, chưa theo layout/design Stitch

### 3.2 `Currently Blocked`

Code đã có nguồn data:

- `MainUiState.blockedApps`
- `BlockedAppsRepository.observeBlockedApps()`

Nhưng `DashboardScreen` hiện chưa render snippet `Currently Blocked` như design.

Trạng thái:

- data đã có
- UI dashboard chưa dùng

### 3.3 Header / profile / streak action

Design có:

- header giàu thị giác
- avatar/profile image
- nút icon lửa ở top-right

Code hiện:

- chỉ có `TopAppBar(title = "Study to Unlock")`
- chưa có model hoặc action cho avatar
- chưa có action cho nút top-right

Trạng thái:

- mới có shell app bar rất cơ bản
- chưa có UI/design mapping cho header của Stitch

## 4. Những phần code đã xử lý nhưng chưa có UI hoặc chưa lộ ra màn riêng

Đây là phần quan trọng để sau này khi có UI thì gắn vào, còn khi chưa gắn thì giữ TODO.

### TODO: Analytics screen riêng

Code đã có:

- `AnalyticsRepository`
- bảng `app_launch_attempts`
- các query tổng hợp analytics trong `AppLaunchAttemptDao`

Nhưng chưa có:

- `Analytics` route
- `AnalyticsScreen`
- tab `Analytics` trong nav thực tế

Gợi ý nối sau này:

- thêm route `analytics`
- cho tab `Analytics` trên bottom bar đi vào màn này
- tận dụng `DashboardSummary` hoặc tách state analytics riêng

### TODO: Block rule detail screen

Code `BlockedAppEntity` đã lưu được:

- `blockType`
- `scheduleId`
- `unlockDurationMinutes`
- `difficulty`
- `questionSetId`
- `isEnabled`

Nhưng UI hiện tại ở `AppPickerScreen` chỉ có:

- danh sách app
- switch bật/tắt

Chưa có UI cho:

- chỉnh thời lượng unlock theo app
- chọn độ khó
- chọn study set theo app
- bật/tắt rule chi tiết
- xem/chỉnh block type

Kết luận:

- logic model đã chuẩn bị sẵn một phần
- chưa có màn `Block Rule Detail`

### TODO: Scheduled blocking UI

Code đã có một phần nền:

- `BlockType.ALWAYS`, `BlockType.SCHEDULED`
- `BlockScheduleEntity`
- `BlockedAppsRepository.isRuleActiveNow(...)`

Nhưng chưa có:

- UI tạo/sửa schedule
- UI gán schedule vào app
- DAO để tạo/cập nhật/xóa schedule đầy đủ
- flow quản lý scheduled rules trong app

Kết luận:

- phần này mới ở mức backend/model partial
- chưa đủ để coi là feature hoàn chỉnh

### TODO: Unlock session status UI

Code đã có:

- `UnlockRepository.grantUnlock(...)`
- `UnlockRepository.getActiveUnlock(...)`
- `UnlockSessionEntity`

Nhưng chưa có UI cho:

- app nào đang được mở khóa tạm thời
- còn bao nhiêu phút
- badge/trạng thái visible trên dashboard hoặc apps screen

Kết luận:

- unlock session đã được lưu
- chưa có UI đọc ra cho người dùng

### TODO: Learning progress UI

Code đã có trong `QuestionEntity`:

- `familiarityLevel`
- `lastReviewedAt`
- `nextReviewDue`
- `correctStreak`
- `incorrectCount`

`ReviewScoringEngine` cũng đã cập nhật các field này sau mỗi review.

Nhưng chưa có UI cho:

- tiến độ học theo set
- item nào yếu / item nào sắp đến hạn
- level/progress trên dashboard hoặc study screen

Kết luận:

- logic progression đã có
- chưa có màn hiển thị progression

### TODO: Study set detail / question editor

Code đã có:

- `StudyContentRepository.observeQuestions(setId)`
- `StudyContentRepository.addQuestion(...)`

Nhưng chưa có UI cho:

- mở chi tiết 1 set
- xem danh sách câu hỏi trong set
- thêm/sửa/xóa câu hỏi
- đổi loại câu hỏi

Kết luận:

- hiện chỉ mới tạo set và seed 1 câu hỏi đầu tiên
- chưa có màn quản lý question thực tế

### TODO: Review session history / analytics sâu hơn

Code đã có:

- `ReviewSessionEntity`
- `ReviewSessionDao.latest()`

Nhưng chưa có UI cho:

- lịch sử review
- kết quả lần review gần nhất
- tỉ lệ pass theo thời gian

Kết luận:

- có dữ liệu nền
- chưa có màn sử dụng

### TODO: Exact alarm permission UI

Code đã có:

- `PermissionRepository.hasExactAlarmAccess()`
- `PermissionStatusBundle.exactAlarmEnabled`
- permission `SCHEDULE_EXACT_ALARM` trong manifest

Nhưng UI hiện tại:

- onboarding và settings chỉ hiện `Accessibility Service`
- `Usage Access`
- không hiển thị trạng thái exact alarm

Kết luận:

- permission đã được check
- chưa được đưa lên UI

### TODO: Default pass threshold

Code đã có:

- `UserPreferencesRepository.defaultPassThreshold`

Nhưng hiện chưa thấy:

- UI chỉnh pass threshold
- `MainUiState` expose field này
- `LockViewModel` hoặc `MemoryReinforcementEngine` dùng preference này

Kết luận:

- preference đã được khai báo
- hiện đang chưa được gắn vào flow thực tế

### TODO: Strict mode mới chỉ lưu setting, chưa có enforcement rõ ràng

Code hiện có:

- `strictModeEnabled` trong DataStore
- UI toggle trong `SettingsScreen`

Nhưng chưa thấy logic chặn/ép hành vi tương ứng:

- chưa ảnh hưởng đến blocker
- chưa thêm xác nhận khi đổi settings
- chưa thay đổi flow unlock

Kết luận:

- setting đã có UI và state
- behavior thực tế chưa được thực thi

## 5. Những chỗ có UI nhưng vẫn còn mức MVP, chưa khớp design Stitch

### Dashboard

Đã có:

- summary cards cơ bản
- danh sách top blocked apps

Chưa khớp Stitch:

- chưa có hero/focus card đúng layout
- chưa có quick actions dạng bento
- chưa có snippet `Currently Blocked`
- chưa có `Analytics` tab
- chưa có visual hierarchy theo design

### Apps screen

Đã có:

- danh sách installed apps
- toggle block

Chưa khớp Stitch `Blocked Apps`:

- chưa có filter
- chưa có block mode tag
- chưa có unlock duration tag
- chưa có block rule detail entry
- chưa có UI icon đẹp theo app

### Lock screen

Đã có:

- luồng block thật
- câu hỏi review
- submit
- unlock result

Chưa khớp Stitch `Lock Screen Intercept` và `Match Pairs Challenge`:

- chưa có màn pause/intercept riêng trước khi vào challenge
- chưa có giao diện challenge kiểu match pairs
- chưa có progress bar kiểu mini-game
- chưa có state success/fail theo visual design đã export

## 6. Gợi ý nối màn dựa trên design hiện tại

Nếu bám theo Home Dashboard của Stitch, luồng nối nên note như sau:

- `Home Dashboard`
  - `Lock Apps` -> `Apps`
  - `Study Sets` -> `Study`
  - `Currently Blocked > Edit` -> `Apps`
  - bottom nav `Apps` -> `Apps`
  - bottom nav `Study` -> `Study`
  - bottom nav `Settings` -> `Settings`
  - bottom nav `Analytics` -> TODO tạo `AnalyticsScreen`

Flow chặn app thực tế hiện đã có:

- `Apps` bật block
- user mở app bị chặn
- `AppBlockAccessibilityService` intercept
- `BlockLauncher` mở `LockActivity`
- pass review -> tạo unlock session

## 7. Danh sách TODO nên giữ lại cho đến khi có UI hoặc gắn xong

- [ ] Thêm route và screen `Analytics`
- [ ] Dùng `blockedApps` để render khối `Currently Blocked` trên Home Dashboard
- [ ] Map lại summary card theo design Stitch
- [ ] Quyết định data source cho `Day Streak`
- [ ] Quyết định data source cho `Level`
- [ ] Tạo block rule detail screen cho từng app
- [ ] Hoàn thiện scheduled blocking flow
- [ ] Thêm UI hiển thị unlock session đang active
- [ ] Thêm UI hiển thị learning progress
- [ ] Tạo study set detail screen
- [ ] Tạo UI thêm/sửa/xóa question
- [ ] Tạo review history / analytics detail screen
- [ ] Đưa `exactAlarmEnabled` lên onboarding/settings nếu thực sự cần
- [ ] Gắn `defaultPassThreshold` vào flow thật hoặc xóa nếu chưa dùng
- [ ] Implement behavior thật cho `strictModeEnabled`
- [ ] Thiết kế lại `DashboardScreen` theo layout Stitch
- [ ] Thiết kế lại `AppPickerScreen` gần với `Blocked Apps` design
- [ ] Tách `Lock Screen Intercept` và `Challenge` thành các màn đúng design nếu muốn bám Stitch

## 8. Kết luận ngắn

Phần code hiện tại đã đủ để nối được các CTA chính từ Home Dashboard sang:

- `Apps`
- `Study`
- `Settings`
- flow chặn app sang `LockActivity`

Điểm thiếu lớn nhất để khớp design hiện tại là:

- chưa có `AnalyticsScreen`
- dashboard chưa render `Currently Blocked`
- chưa có block rule detail
- nhiều logic đã có nhưng chưa có UI tương ứng

Khi một TODO ở trên được làm xong và có màn/UI tương ứng, có thể xóa mục đó khỏi file này.
