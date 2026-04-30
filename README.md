🔐 Auth Demo — Spring Boot JWT Authentication
Hệ thống xác thực người dùng hoàn chỉnh sử dụng JWT + Refresh Token, xây dựng với Spring Boot 3.x và Spring Security.

🚀 Tính năng

✅ Đăng ký tài khoản với validation đầy đủ
✅ Đăng nhập bằng username hoặc email
✅ JWT Access Token (hết hạn sau 15 phút)
✅ Refresh Token (hết hạn sau 7 ngày, lưu DB)
✅ Tự động làm mới Access Token khi hết hạn
✅ Đăng xuất — thu hồi Refresh Token
✅ Phân quyền theo Role (USER / ADMIN)
✅ Scheduled job dọn dẹp token hết hạn mỗi ngày lúc 2AM
✅ Global Exception Handler — format lỗi thống nhất
✅ Frontend HTML/CSS/JS thuần — tích hợp auto token refresh

🛠️ Công nghệ sử dụng
java 17, spring boot 3.4.x, postgreesql, spring security 6, JWT token, spring data jpa/hibernate, maven, html/css/js

🎓 Mục đích học tập
Project này được xây dựng để hiểu sâu về:

Cơ chế hoạt động của Spring Security Filter Chain
JWT stateless authentication — tại sao không cần session
Refresh Token pattern — tại sao cần 2 loại token
UserDetails / UserDetailsService — cách Spring Security load user
@ConfigurationProperties — đọc config type-safe
Global Exception Handling với @RestControllerAdvice
Scheduled Tasks với @Scheduled


👤 Tác giả
Dang Thanh
GitHub: @thanhdd34
Email: thanhdd34@gmail.com
