# Phan 1 - Phan tich logic quan ly Refresh Token

## 1. Phan tich logic hien tai

Trong mo hinh quan ly Refresh Token thong thuong, `RefreshTokenService` thuong chiu trach nhiem tao token moi, kiem tra token con han hay khong, va thu hoi token khi nguoi dung dang xuat. `RefreshTokenRepository` thuong cung cap cac thao tac nhu tim token theo chuoi token, luu token moi, va xoa mot token cu the.

Neu co che hien tai chi xoa hoac vo hieu hoa mot Refresh Token cu the khi goi API logout, he thong chi ket thuc dung phien dang gui request logout. Vi du: nguoi dung dang nhap tren dien thoai va may tinh bang. Khi dang xuat tren dien thoai, Refresh Token cua dien thoai bi xoa, nhung Refresh Token tren may tinh bang van con hieu luc.

Co che nay phu hop voi nghiep vu "dang xuat thiet bi hien tai", nhung chua du cho nghiep vu "dang xuat tat ca thiet bi". Neu nguoi dung mat thiet bi, nghi ngo tai khoan bi lo, hoac doi mat khau, he thong can co kha nang thu hoi tat ca Refresh Token dang ton tai cua tai khoan do.

## 2. Danh gia tinh hieu qua khi dang xuat tren nhieu thiet bi

Co che thu hoi mot token cu the co uu diem la chinh xac voi phien hien tai va khong lam gian doan cac phien hop le tren thiet bi khac. Tuy nhien, no khong giai quyet duoc cac tinh huong bao mat co pham vi tai khoan.

Han che lon nhat la repository/service khong co thao tac xoa tat ca token theo `userId`. Khi khong co thao tac nay, backend khong the dap ung yeu cau dang xuat toan bo thiet bi mot cach gon va an toan. Neu chi dua vao token client gui len, server khong co cach nao biet va thu hoi cac token khac dang thuoc cung nguoi dung.

Ngoai ra, neu Refresh Token khong gan voi dinh danh thiet bi/phien, he thong kho phan biet token nao thuoc dien thoai, token nao thuoc may tinh bang, trinh duyet nao, hoac lan dang nhap nao. Dieu nay lam cho API logout hien tai thieu ngu canh nghiep vu.

## 3. Cac han che hien co

- Chua co truong `deviceId` de dinh danh thiet bi hoac phien tao ra Refresh Token.
- Logout hien tai chi thu hoi mot Refresh Token cu the, khong ho tro dang xuat tat ca thiet bi theo `userId`.
- Neu mot thiet bi tao nhieu Refresh Token, he thong co the de lai cac token cu neu khong xoa token theo cap `userId + deviceId`.
- Chua co co che don dep Refresh Token het han trong database.
- Token het han van ton tai trong database lam tang dung luong luu tru, lam cham truy van theo thoi gian, va tang be mat rui ro neu database hoac logic kiem tra token bi khai thac.

## 4. Phuong an cai tien

Mo rong entity `RefreshToken` bang cach bo sung truong `deviceId` kieu `String`. Moi Refresh Token se duoc gan voi mot `userId` va mot `deviceId`. Cap `userId + deviceId` dai dien cho mot phien dang nhap tren mot thiet bi hoac mot client cu the.

Khi tao Refresh Token moi, `createRefreshToken(userId, deviceId)` can dam bao `deviceId` luon co gia tri. Client co the gui `deviceId` len qua request body hoac header, vi du `X-Device-Id`. Neu client khong gui, server co the tao UUID moi. Khi server tao UUID moi, gia tri nay can duoc tra lai cho client de client luu va gui lai trong cac request logout/refresh tiep theo.

Voi logout thiet bi hien tai, API `/api/auth/logout` nen nhan `userId` va `deviceId`, sau do xoa Refresh Token theo cap `userId + deviceId`. Cach nay dam bao dang xuat tren dien thoai khong lam mat phien tren may tinh bang.

Voi logout toan bo thiet bi, API `/api/auth/logoutAllDevices` chi can xac dinh `userId`, sau do xoa tat ca Refresh Token cua nguoi dung do. Thao tac xoa nhieu ban ghi can dat trong transaction bang `@Transactional` de dam bao tinh toan ven du lieu.

Voi don dep token het han, `RefreshTokenService` nen co mot ham nhu `cleanupExpiredRefreshTokens()`. Ham nay lay thoi diem hien tai, sau do goi repository xoa tat ca token co `expiryDate` nho hon thoi diem hien tai. Sau nay co the goi ham nay tu mot scheduled job, vi du moi ngay mot lan hoac moi vai gio tuy quy mo he thong.

## 5. Vai tro cua deviceId

`deviceId` la diem neo nghiep vu quan trong de backend quan ly nhieu phien dang nhap cua cung mot tai khoan. Khong co `deviceId`, backend chi thay cac token rieng le va kho lien ket chung voi thiet bi/phien cu the. Khi co `deviceId`, he thong co the:

- Thu hoi dung phien hien tai ma khong anh huong thiet bi khac.
- Thu hoi tat ca phien cua mot user khi can xu ly su co bao mat.
- Hien thi danh sach thiet bi dang dang nhap trong tuong lai.
- Giam viec ton tai nhieu token cu tren cung mot thiet bi bang cach xoa token theo `userId + deviceId` truoc khi tao token moi.

## 6. Tom tat quy tac nghiep vu moi

- Moi Refresh Token phai co `userId`, `deviceId`, `token`, va `expiryDate`.
- `createRefreshToken` phai gan `deviceId`; neu client khong gui thi server tao UUID.
- `/api/auth/logout` xoa token theo `userId + deviceId`.
- `/api/auth/logoutAllDevices` xoa tat ca token theo `userId`.
- `cleanupExpiredRefreshTokens()` xoa token co `expiryDate` da qua han.
- Cac thao tac xoa nhieu ban ghi phai duoc boc trong transaction.
