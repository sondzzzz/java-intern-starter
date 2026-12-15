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

void soNguyenTo() {
    int n;
    while (true) {
        String nhap = IO.readln("Nhập n (n > 1): ");
        try {
            n = Integer.parseInt(nhap.trim());
            if (n > 1) {
                break;
            }
            IO.println("n phải lớn hơn 1, nhập lại");
        } catch (NumberFormatException e) {
            IO.println("Phải nhập số nguyên");
        }
    }

    int dem = 0;
    for (int i = 2; i <= n; i++) {
        if (laSoNguyenTo(i)) {
            IO.print(i + " ");
            dem++;
        }
    }
    IO.println("");
    IO.println("Có " + dem + " số nguyên tố");
}

boolean laSoNguyenTo(int so) {
    if (so < 2) {
        return false;
    }
    for (int i = 2; i * i <= so; i++) {
        if (so % i == 0) {
            return false;
        }
    }
    return true;
}

void mang() {
    int n = nhapSoNguyen("Nhập số phần tử n (n > 0): ");
    while (n <= 0) {
        IO.println("n phải lớn hơn 0, vui lòng nhập lại.");
        n = nhapSoNguyen("Nhập số phần tử n (n > 0): ");
    }

    int[] mang = new int[n];
    for (int i = 0; i < n; i++) {
        mang[i] = nhapSoNguyen("Nhập phần tử thứ " + (i + 1) + ": ");
    }

    int tong = 0;
    int lonNhat = mang[0];
    int nhoNhat = mang[0];
    for (int i = 0; i < n; i++) {
        tong = tong + mang[i];
        if (mang[i] > lonNhat) {
            lonNhat = mang[i];
        }
        if (mang[i] < nhoNhat) {
            nhoNhat = mang[i];
        }
    }

    double trungBinh = (double) tong / n;
    IO.println("Tổng: " + tong + " | Lớn nhất: " + lonNhat + " | Nhỏ nhất: " + nhoNhat
            + " | Trung bình: " + String.format("%.2f", trungBinh));

    sapXepTangDan(mang);

    IO.print("Sau khi sắp xếp:");
    for (int i = 0; i < n; i++) {
        IO.print(" " + mang[i]);
    }
    IO.println("");
}

int nhapSoNguyen(String loiNhac) {
    while (true) {
        try {
            return Integer.parseInt(IO.readln(loiNhac).trim());
        } catch (NumberFormatException e) {
            IO.println("Vui lòng nhập số nguyên, thử lại.");
        }
    }
}

void sapXepTangDan(int[] mang) {
    for (int i = 0; i < mang.length - 1; i++) {
        for (int j = 0; j < mang.length - 1 - i; j++) {
            if (mang[j] > mang[j + 1]) {
                int tam = mang[j];
                mang[j] = mang[j + 1];
                mang[j + 1] = tam;
            }
        }
    }
}

void xuLyChuoi() {
    String cau = IO.readln("Nhập một câu: ");

    IO.println("Số từ: " + demSoTu(cau));
    IO.println("Đảo ngược: " + daoNguoc(cau));
    if (laPalindrome(cau)) {
        IO.println("Palindrome: Có");
    } else {
        IO.println("Palindrome: Không");
    }
    IO.println("Viết hoa chữ đầu: " + vietHoaChuDau(cau));
}

int demSoTu(String cau) {
    String sach = cau.trim();
    if (sach.isEmpty()) {
        return 0;
    }
    String[] cacTu = sach.split("\\s+");
    return cacTu.length;
}

String daoNguoc(String cau) {
    return new StringBuilder(cau).reverse().toString();
}

boolean laPalindrome(String cau) {
    String thuong = cau.trim().toLowerCase();
    if (thuong.isEmpty()) {
        return false;
    }
    return thuong.equals(daoNguoc(thuong));
}

String vietHoaChuDau(String cau) {
    String sach = cau.trim();
    if (sach.isEmpty()) {
        return "";
    }
    String[] cacTu = sach.split("\\s+");
    StringBuilder ketQua = new StringBuilder();
    for (int i = 0; i < cacTu.length; i++) {
        String tu = cacTu[i];
        String chuDau = tu.substring(0, 1).toUpperCase();
        String phanConLai = tu.substring(1).toLowerCase();
        if (i > 0) {
            ketQua.append(" ");
        }
        ketQua.append(chuDau).append(phanConLai);
    }
    return ketQua.toString();
}
