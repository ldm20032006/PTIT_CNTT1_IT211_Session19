Phần 1 - Phân tích logic
1. Lỗ hổng HARDCODED_SECRET_KEY
   Đoạn code gây lỗi
   private static final String HARDCODED_SECRET_KEY =
   "ThisIsAVerySecretKeyButItsHardcodedAndTooShort";

Khóa bí mật được ghi trực tiếp trong source code.

Tại sao nguy hiểm?

Secret Key là thành phần dùng để:

Ký (sign) JWT
Xác thực (verify) JWT

Nếu kẻ tấn công lấy được Secret Key, họ có thể:

Tự tạo JWT mới.
Thay đổi nội dung JWT.
Giả mạo người dùng khác.
Leo thang đặc quyền thành Admin.

Ví dụ:

String perfectlyForgedToken = Jwts.builder()
.setSubject("admin")
.signWith(realSecretKeyForAttacker, SignatureAlgorithm.HS256)
.compact();

Do token được ký bằng đúng Secret Key nên:

service.validateToken(perfectlyForgedToken)

sẽ trả về:

true

Mặc dù token này không được hệ thống cấp phát.

Các cách Secret Key có thể bị lộ
Truy cập source code

Ví dụ:

GitHub public
GitLab bị cấu hình sai
Rò rỉ source code
Reverse Engineering

Nếu ứng dụng được đóng gói:

app.jar

kẻ tấn công có thể:

jad app.jar

hoặc

jd-gui app.jar

để đọc source code.

Memory Dump

Trong một số trường hợp:

Secret Key

có thể bị đọc từ bộ nhớ tiến trình.

Hậu quả

Nếu lấy được Secret Key:

Authentication bị phá vỡ hoàn toàn

Kẻ tấn công có thể:

Mạo danh admin
Truy cập dữ liệu khách hàng
Thực hiện giao dịch trái phép
Chiếm quyền toàn bộ hệ thống
2. Lỗ hổng ACCESS_TOKEN_EXPIRATION_DAYS
   Đoạn code gây lỗi
   private static final long ACCESS_TOKEN_EXPIRATION_DAYS = 30;

và

Instant expiry =
now.plus(ACCESS_TOKEN_EXPIRATION_DAYS, ChronoUnit.DAYS);

Token sống:

30 ngày
Tại sao nguy hiểm?

Access Token là bằng chứng xác thực.

Nếu token bị đánh cắp:

Kẻ tấn công không cần mật khẩu

vẫn có thể sử dụng API.

Ví dụ:

GET /api/orders
Authorization: Bearer stolen_token
Kịch bản tấn công
Bị đánh cắp qua XSS
localStorage.getItem("token");
Bị đánh cắp qua HTTPS bị cấu hình sai
Bị đánh cắp trên thiết bị người dùng
Hậu quả

Nếu token có tuổi thọ:

30 ngày

thì hacker có:

720 giờ

để khai thác.

Trong khi nếu token chỉ tồn tại:

15 phút

thì cửa sổ tấn công giảm đáng kể.

Kết luận về hai lỗ hổng
Lỗ hổng	Mức độ
Hardcoded Secret Key	Critical
Access Token 30 ngày	High

Khi kết hợp lại:

Kẻ tấn công có thể tự tạo token admin
và sử dụng token đó trong 30 ngày.

Đây là rủi ro cực kỳ nghiêm trọng.
