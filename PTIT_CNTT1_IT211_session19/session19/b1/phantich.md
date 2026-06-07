Nguyên nhân gốc rễ là biến:

ACCESS_TOKEN_EXPIRATION_MS

được cấu hình sai:

private final long ACCESS_TOKEN_EXPIRATION_MS = TimeUnit.SECONDS.toMillis(30);

Điều này làm Access Token chỉ có thời hạn 30 giây thay vì 15 phút theo yêu cầu nghiệp vụ. Sau 30 giây, JWT hết hạn, phương thức validateToken() trả về false, các request bị từ chối và người dùng buộc phải đăng nhập lại liên tục, gây trải nghiệm sử dụng không liền mạch.