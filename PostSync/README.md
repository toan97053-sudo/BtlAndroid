# PostSync – Bài 2: Gọi API & Background Worker

Ứng dụng Android (Java) đọc danh sách bài viết từ API công khai
[JSONPlaceholder](https://jsonplaceholder.typicode.com), lưu cache bằng Room và đồng bộ định kỳ ở nền bằng WorkManager.

## Chạy ứng dụng

1. Mở thư mục này bằng **Android Studio** (bản có hỗ trợ AGP 8.9, ví dụ Ladybug trở lên), chờ Gradle sync.
2. Chọn máy ảo hoặc điện thoại (Android 8.0 / API 26 trở lên), bấm **Run**.
3. Chạy unit test: `./gradlew testDebugUnitTest` (Windows: `gradlew.bat testDebugUnitTest`).

Lần đầu chạy test, Robolectric sẽ tự tải thêm gói Android giả lập nên cần có Internet.

## Đối chiếu với yêu cầu của đề

### Bắt buộc

| Yêu cầu | Làm ở đâu |
|---|---|
| App đọc `/posts`, RecyclerView với đủ 3 trạng thái và nút Thử lại | `ui/MainActivity` + `ui/PostListViewModel` + `ui/UiState`. Ba trạng thái `LOADING` (vòng xoay), `SUCCESS` (danh sách), `ERROR` (thông báo + nút **Thử lại**). Layout: `activity_main.xml` |
| Màn hình chi tiết gọi `/posts/{id}` | `ui/PostDetailActivity` + `ui/PostDetailViewModel`, gọi `PostApi.getPost(id)`. Màn hình này cũng có loading, lỗi và nút Thử lại |
| SyncWorker định kỳ, ràng buộc mạng, dùng unique work | `work/SyncWorker`, `work/SyncScheduler.schedulePeriodic()`: `PeriodicWorkRequest` 15 phút, `NetworkType.CONNECTED`, `enqueueUniquePeriodicWork(..., KEEP, ...)`. Gọi từ `App.onCreate()` |
| Thông báo khi đồng bộ xong (xin POST_NOTIFICATIONS) | `notify/NotificationHelper` (kênh `sync_channel`). Xin quyền lúc chạy ở `MainActivity.askNotificationPermission()`, khai báo trong `AndroidManifest.xml` |

### Nâng cao (cộng điểm): đã làm đủ 4/4

| Yêu cầu | Làm ở đâu |
|---|---|
| Room làm cache, offline-first | `data/AppDatabase`, `data/PostDao`, `data/PostRepository`. Giao diện luôn đọc từ Room. Mất mạng mà còn cache thì vẫn hiện danh sách kèm banner "Đang hiển thị dữ liệu đã lưu" |
| Màn hình tạo bài viết bằng POST | `ui/CreatePostActivity` + `ui/CreatePostViewModel`, gọi `PostApi.createPost()` |
| Kéo để làm mới | `SwipeRefreshLayout` trong `activity_main.xml`, xử lý ở `MainActivity` |
| Unit test cho Worker bằng work-testing | `app/src/test/.../SyncWorkerTest` (thành công, lỗi mạng thì thử lại, lần thử thứ 3 thì thất bại) và `SyncSchedulerTest` (unique work, chỉ chạy khi có mạng) |

## Luồng hoạt động

```
Giao diện ──đọc──► Room (cache) ◄──ghi── PostRepository ◄── Retrofit ──► JSONPlaceholder
                                              ▲
SyncWorker (WorkManager, cần mạng) ───────────┘ ──► Thông báo "Đồng bộ hoàn tất"
```

- ViewModel và Worker dùng chung `PostRepository`, lấy qua `ServiceLocator`. Unit test thay bằng repository giả nên không cần mạng.
- Việc gọi mạng luôn chạy trên luồng nền (`AppExecutors`, hoặc luồng của Worker), không bao giờ trên luồng chính.
- JSONPlaceholder là API giả lập: `POST /posts` trả về `id = 101` nhưng không lưu thật. Vì vậy bài tạo xong được lưu vào Room với id riêng (từ 101 trở lên) để hiện trong danh sách.

## Kịch bản quay video demo (≤ 1 phút, có cảnh tắt mạng)

**Chuẩn bị trước khi quay:** xóa dữ liệu app (Cài đặt → Ứng dụng → PostSync → Bộ nhớ → Xóa dữ liệu) và **bật chế độ máy bay**.

| Giây | Thao tác | Chứng minh |
|---|---|---|
| 0–10 | Mở app khi đang tắt mạng → hiện vòng xoay rồi màn hình lỗi | Trạng thái Loading và Error |
| 10–20 | Tắt chế độ máy bay → bấm **Thử lại** → danh sách hiện ra | Nút Thử lại, trạng thái Success |
| 20–28 | Chạm một bài → màn hình chi tiết → quay lại | `/posts/{id}` |
| 28–40 | Bật máy bay → kéo để làm mới → banner "Đang hiển thị dữ liệu đã lưu" vẫn còn danh sách | Room offline-first, SwipeRefresh |
| 40–50 | Bấm **Viết bài** → nhập tiêu đề, nội dung → **Đăng bài** → bài mới nằm đầu danh sách | POST |
| 50–60 | (Máy bay đang bật) Menu ⋮ → **Đồng bộ ngay** → tắt máy bay → thông báo "Đồng bộ hoàn tất" hiện lên | Worker có ràng buộc mạng + thông báo |

Chu kỳ tối thiểu của `PeriodicWorkRequest` là 15 phút nên không thể chờ trong video. Vì thế app có mục **Đồng bộ ngay**: cùng một `SyncWorker` và cùng ràng buộc mạng nhưng chạy một lần.

Gợi ý bật/tắt mạng nhanh trên máy ảo: kéo thanh trạng thái xuống, bấm biểu tượng chế độ máy bay.

## Đưa lên GitHub

Tạo repository trống trên GitHub, rồi chạy trong thư mục dự án:

```bash
git init
git add .
git commit -m "Bai 2: Goi API va Background Worker"
git branch -M main
git remote add origin https://github.com/<ten-tai-khoan>/<ten-repo>.git
git push -u origin main
```

`.gitignore` đã loại `local.properties`, `.gradle` và `build/`.

## Công nghệ

Java 11 · Retrofit 2 + Gson · OkHttp · Room 2.6 · WorkManager 2.10 · ViewModel/LiveData · RecyclerView + ListAdapter/DiffUtil · SwipeRefreshLayout · Material 3 · Robolectric + work-testing
