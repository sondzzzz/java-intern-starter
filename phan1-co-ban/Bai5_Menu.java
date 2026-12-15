// ============================================================
// BÀI 5 - MENU
// Chạy:  java phan1-co-ban/Bai5_Menu.java
//
// Gộp bài 1 -> 4 vào CÙNG MỘT FILE này, mỗi bài là một hàm, và làm menu:
//
//   ===== MENU =====
//   1. Máy tính
//   2. Số nguyên tố
//   3. Mảng
//   4. Xử lý chuỗi
//   0. Thoát
//   Chọn:
//
// Yêu cầu:
//   - Chạy xong một chức năng thì quay lại menu, chọn 0 mới thoát.
//   - Gõ chữ hoặc số ngoài 0-4 -> in "Lựa chọn không hợp lệ" rồi hiện lại menu.
//
// Khung menu đã có sẵn bên dưới, chỉ cần điền phần TODO.
// ============================================================

void main() {
    while (true) {
        IO.println("");
        IO.println("===== MENU =====");
        IO.println("1. Máy tính");
        IO.println("2. Số nguyên tố");
        IO.println("3. Mảng");
        IO.println("4. Xử lý chuỗi");
        IO.println("0. Thoát");
        String chon = IO.readln("Chọn: ").trim();

        switch (chon) {
            case "1" -> mayTinh();
            case "2" -> soNguyenTo();
            case "3" -> mang();
            case "4" -> xuLyChuoi();
            case "0" -> {
                IO.println("Tạm biệt!");
                return;
            }
            default -> IO.println("Lựa chọn không hợp lệ");
        }
    }
}

void mayTinh() {
    IO.println("TODO: chép code bài 1 vào đây");
}

void soNguyenTo() {
    IO.println("TODO: chép code bài 2 vào đây");
}

void mang() {
    IO.println("TODO: chép code bài 3 vào đây");
}

void xuLyChuoi() {
    IO.println("TODO: chép code bài 4 vào đây");
}
