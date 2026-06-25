# Phần 1 - Phân tích logic: Vấn đề Access Token hết hạn sớm

## 1. Xác định vấn đề

Trong lớp `TokenService`, hằng số `ACCESS_TOKEN_EXPIRATION_MS` được khai báo như sau:

```java
private final long ACCESS_TOKEN_EXPIRATION_MS = TimeUnit.SECONDS.toMillis(30); // 30 giây
```

Dòng code trên sử dụng `TimeUnit.SECONDS.toMillis(30)` để chuyển đổi **30 giây** sang đơn vị **mili-giây**, kết quả là **30.000 ms** (tức 30 giây).

## 2. Phân tích nguyên nhân gốc rễ

### Luồng hoạt động của `generateAccessToken`:

1. Khi phương thức `generateAccessToken(String username)` được gọi, hệ thống lấy thời điểm hiện tại: `Date now = new Date()`.
2. Thời điểm hết hạn được tính bằng: `Date expiryDate = new Date(now.getTime() + ACCESS_TOKEN_EXPIRATION_MS)`.
3. Vì `ACCESS_TOKEN_EXPIRATION_MS = 30.000 ms` (30 giây), nên `expiryDate` chỉ cách thời điểm tạo token **30 giây**.
4. Token được ký (sign) với claim `exp` (expiration) = thời điểm hiện tại + 30 giây.

### Luồng hoạt động của `validateToken`:

1. Khi phương thức `validateToken(String token)` được gọi, thư viện `jjwt` sẽ parse token và tự động kiểm tra claim `exp`.
2. Nếu thời điểm hiện tại **vượt quá** giá trị `exp` trong token (tức đã qua 30 giây kể từ khi token được tạo), thư viện sẽ ném ra `ExpiredJwtException`.
3. Khối `catch (Exception e)` bắt ngoại lệ này và trả về `false`, đồng nghĩa với việc token bị coi là **không hợp lệ**.

### Hệ quả đối với người dùng:

- Người dùng đăng nhập → nhận Access Token với thời hạn 30 giây.
- Sau 30 giây, mọi request gửi kèm token này đều bị từ chối vì `validateToken` trả về `false`.
- Hệ thống yêu cầu người dùng **đăng nhập lại** để lấy token mới.
- Chu kỳ này lặp đi lặp lại liên tục, gây ra trải nghiệm gián đoạn và khó chịu.

## 3. Sai lệch so với yêu cầu nghiệp vụ

| Tiêu chí | Yêu cầu nghiệp vụ (Lesson 01) | Giá trị thực tế trong code |
|---|---|---|
| Thời gian sống Access Token | **15 phút** (900.000 ms) | **30 giây** (30.000 ms) |
| Đơn vị sử dụng trong `TimeUnit` | `TimeUnit.MINUTES.toMillis(15)` | `TimeUnit.SECONDS.toMillis(30)` |

**Kết luận:** Nguyên nhân gốc rễ là lập trình viên đã sử dụng sai đơn vị thời gian (`SECONDS` thay vì `MINUTES`) và sai giá trị (`30` thay vì `15`). Thay vì cấu hình Access Token có thời hạn **15 phút** theo yêu cầu nghiệp vụ, code hiện tại chỉ đặt thời hạn **30 giây**, khiến token hết hạn nhanh gấp 30 lần so với mong đợi.

## 4. Giải pháp

Sửa đổi giá trị `ACCESS_TOKEN_EXPIRATION_MS` từ:

```java
private final long ACCESS_TOKEN_EXPIRATION_MS = TimeUnit.SECONDS.toMillis(30);
```

Thành:

```java
private final long ACCESS_TOKEN_EXPIRATION_MS = TimeUnit.MINUTES.toMillis(15);
```

Thay đổi này đảm bảo Access Token có thời hạn đúng **15 phút** (900.000 ms), phù hợp với yêu cầu nghiệp vụ và cân bằng giữa bảo mật (token ngắn hạn) và trải nghiệm người dùng (không phải đăng nhập lại quá thường xuyên).
