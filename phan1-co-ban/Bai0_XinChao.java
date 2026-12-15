// ============================================================
// MẪU - bài này đã làm sẵn, đọc kỹ rồi làm các bài tiếp theo.
//
// Cách chạy (đứng ở thư mục gốc của project):
//     java phan1-co-ban/Bai0_XinChao.java
//
// Từ Java 25, một chương trình nhỏ chỉ cần hàm main(), không cần
// viết "public class ...", không cần "public static void main(String[] args)".
//   - IO.println(...)  : in một dòng ra màn hình
//   - IO.readln("...") : in câu hỏi rồi đọc một dòng người dùng gõ vào
// ============================================================

void main() {
    // 1. Đọc dữ liệu người dùng nhập (luôn là chuỗi - String)
    String ten = IO.readln("Bạn tên gì? ");

    // 2. Đọc một số: phải đổi chuỗi sang số bằng Integer.parseInt
    //    Nếu người dùng gõ chữ thì parseInt báo lỗi -> bắt lỗi bằng try/catch
    int namSinh;
    try {
        namSinh = Integer.parseInt(IO.readln("Bạn sinh năm nào? ").trim());
    } catch (NumberFormatException e) {
        IO.println("Năm sinh phải là số. Kết thúc chương trình.");
        return;
    }

    // 3. Tính toán và gọi một hàm (method) tự viết ở dưới
    int tuoi = tinhTuoi(namSinh);

    // 4. In kết quả. Có thể ghép chuỗi bằng dấu +
    IO.println("Xin chào " + ten + "!");
    IO.println("Năm nay bạn " + tuoi + " tuổi.");

    // 5. Câu lệnh điều kiện if / else
    if (tuoi >= 18) {
        IO.println("Bạn đã đủ 18 tuổi.");
    } else {
        IO.println("Bạn chưa đủ 18 tuổi.");
    }

    // 6. Vòng lặp for: in các số từ 1 đến 5
    for (int i = 1; i <= 5; i++) {
        IO.print(i + " ");
    }
    IO.println("");
}

// Một hàm nhận vào năm sinh, trả về số tuổi
int tinhTuoi(int namSinh) {
    int namHienTai = java.time.LocalDate.now().getYear();
    return namHienTai - namSinh;
}
