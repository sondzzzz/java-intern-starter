// ============================================================
// BÀI 1 - MÁY TÍNH
// Chạy:  java phan1-co-ban/Bai1_MayTinh.java
//
// Yêu cầu:
//   - Nhập số thứ nhất, số thứ hai (có thể là số thập phân, ví dụ 2.5)
//   - Nhập phép tính: + - * /
//   - In ra kết quả, ví dụ:  2.5 * 4 = 10.0
//   - Chia cho 0           -> in "Không thể chia cho 0", không được crash
//   - Gõ chữ thay vì số     -> in "Vui lòng nhập số", không được crash
//   - Gõ phép tính lạ (vd %) -> in "Phép tính không hợp lệ"
//
// Gợi ý: Double.parseDouble(...) để đổi chuỗi sang số thập phân,
//        dùng switch để chọn phép tính.
// ============================================================

void main() {
    double a, b;
    try {
        a = Double.parseDouble(IO.readln("Nhập số thứ nhất: ").trim());
        b = Double.parseDouble(IO.readln("Nhập số thứ hai: ").trim());
    } catch (NumberFormatException e) {
        IO.println("Vui lòng nhập số");
        return;
    }
    String phepTinh = IO.readln("Nhập phép tính (+ - * /): ").trim();

    double ketQua;
    switch (phepTinh) {
        case "+" -> ketQua = a + b;
        case "-" -> ketQua = a - b;
        case "*" -> ketQua = a * b;
        case "/" -> {
            if (b == 0) {
                IO.println("Không thể chia cho 0");
                return;
            }
            ketQua = a / b;
        }
        default -> {
            IO.println("Phép tính không hợp lệ");
            return;
        }
    }
    IO.println(a + " " + phepTinh + " " + b + " = " + ketQua);
}
