# Java intern starter

Project khung cho bài tập **Java cơ bản và Java + Oracle**. Đề bài chi tiết xem trong tài liệu bài tập.

## Quy ước

- File có chữ **MẪU** ở đầu: đã làm sẵn, chạy được. Đọc kỹ trước khi làm bài cùng phần.
- File / hàm có chữ **TODO**: phần bạn phải làm.
- Hàm chưa làm đang `throw new UnsupportedOperationException("TODO")`. Làm xong thì xóa dòng đó đi.

## Cài đặt (làm một lần)

1. **JDK 25**: tải Eclipse Temurin 25 tại https://adoptium.net. Kiểm tra: `java -version` phải ra `25`.
2. **IntelliJ IDEA Community**: File → Open → chọn thư mục project này. IntelliJ tự nhận Maven.
   Vào File → Project Structure → SDK, chọn JDK 25.
3. **Docker Desktop** (từ Phần 4): để chạy Oracle trên máy.
4. **DBeaver** (từ Phần 4): để xem bảng, chạy file SQL.

## Cấu trúc

```text
phan1-co-ban/            Phần 1: mỗi file là một chương trình nhỏ
src/main/java/vn/intern/
  phan2/                 Phần 2: model, repository, service, App (menu)
  phan3/                 Phần 3: exception, đọc ghi file CSV, Stream
  phan4/                 Phần 4: kết nối Oracle bằng JDBC
  phan5/                 Phần 5: transaction, batch, tìm kiếm, phân trang
src/main/resources/      db.properties.example (cấu hình kết nối DB)
src/test/java/           unit test
data/                    file CSV mẫu (Phần 3)
sql/                     script tạo bảng, dữ liệu mẫu, procedure (Phần 4, 5)
docker-compose.yml       chạy Oracle Free bằng Docker
```

## Phần 1: chạy từng file

Đứng ở thư mục gốc project, gõ:

```bash
java phan1-co-ban/Bai0_XinChao.java
```

Không cần biên dịch trước, không cần IntelliJ. Từ Java 25 chương trình nhỏ chỉ cần `void main() { ... }`.

## Phần 2, 3: chạy bằng IntelliJ hoặc Maven

- IntelliJ: mở file có hàm `main` (ví dụ `vn/intern/phan2/App.java`), bấm nút ▶ bên cạnh.
- Maven:

```bash
mvn -q compile exec:java -Dexec.mainClass=vn.intern.phan2.App
mvn test        # chạy toàn bộ unit test
```

## Phần 4, 5: cần Oracle

```bash
# 1. Bật Oracle (lần đầu tải image mất vài phút)
docker compose up -d
docker compose logs -f          # đợi tới khi thấy: DATABASE IS READY TO USE!   (Ctrl+C để thoát log)

# 2. Tạo bảng và dữ liệu mẫu
#    Cách dễ: mở DBeaver, kết nối theo thông tin bên dưới, mở file sql/01_tao_bang.sql rồi chạy (Alt+X)
#    Hoặc dòng lệnh:
docker exec -i -e NLS_LANG=AMERICAN_AMERICA.AL32UTF8 oracle-intern \
  sqlplus -s intern/Intern123@//localhost/FREEPDB1 < sql/01_tao_bang.sql

# 3. Tạo file cấu hình kết nối
cp src/main/resources/db.properties.example src/main/resources/db.properties

# 4. Chạy thử
mvn -q compile exec:java -Dexec.mainClass=vn.intern.phan4.JdbcDemo
```

Thông tin kết nối (DBeaver):

| Mục | Giá trị |
| --- | --- |
| Host / Port | localhost / 1521 |
| Service name | FREEPDB1 |
| User / Password | intern / Intern123 |

## Lỗi hay gặp

| Lỗi | Cách xử lý |
| --- | --- |
| `release version 25 not supported` | IntelliJ hoặc Maven đang dùng JDK cũ. Chọn lại JDK 25 trong Project Structure, kiểm tra `mvn -version`. |
| `Không tìm thấy db.properties` | Chưa làm bước 3 của Phần 4. |
| `ORA-12541` / `Connection refused` | Oracle chưa bật hoặc chưa khởi động xong. Xem `docker compose logs -f`. |
| `ORA-00942: table or view does not exist` | Chưa chạy `sql/01_tao_bang.sql`. |
| Tiếng Việt in ra màn hình thành dấu `?` (Windows cmd) | Gõ `chcp 65001` trước khi chạy, hoặc dùng Windows Terminal / console của IntelliJ. |
| Tiếng Việt trong DB bị lỗi font | Chạy SQL bằng DBeaver, hoặc thêm `-e NLS_LANG=AMERICAN_AMERICA.AL32UTF8` như lệnh trên. |

## Kết quả đo thời gian (Phần 5)

### 1. Sinh dữ liệu lớn (`BatchInsertDemo`)

| Bước / Cách thực hiện | Khối lượng dữ liệu | Thời gian |
| --- | --- | --- |
| Tạo khách hàng bằng batch | 1.000 khách hàng | 147 ms |
| Cách 1: từng dòng, `auto-commit = true` | 1.000 đơn (3.013 item) | 7.762 ms |
| Cách 2: từng dòng, `commit` cuối | 1.000 đơn (3.013 item) | 2.089 ms |
| Cách 3: batch 1.000 dòng, `commit` cuối | 1.000 đơn (3.013 item) | 269 ms |
| Cách 3: nạp bộ dữ liệu lớn chính thức | 100.000 đơn (300.296 item) | 21.050 ms |

### 2. Connection Pool (`ConnectionPoolBenchmark` — 1.000 lần tìm kiếm)

| Cách lấy `Connection` | Tổng thời gian | Trung bình / lần |
| --- | --- | --- |
| Trước: `DriverManager` | 72.622 ms | 72,62 ms |
| Sau: `HikariCP` (`maximumPoolSize = 10`) | 9.670 ms | 9,67 ms |
