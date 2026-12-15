// ============================================================
// BÀI 2 - SỐ NGUYÊN TỐ
// Chạy:  java phan1-co-ban/Bai2_SoNguyenTo.java
//
// Số nguyên tố là số lớn hơn 1, chỉ chia hết cho 1 và chính nó.
// Ví dụ: 2, 3, 5, 7, 11, 13...
//
// Yêu cầu:
//   - Nhập số n (n > 1). Nhập sai thì hỏi lại cho tới khi đúng.
//   - In tất cả số nguyên tố từ 2 đến n trên một dòng.
//   - In thêm: "Có X số nguyên tố".
//
// Ví dụ: n = 20  ->  2 3 5 7 11 13 17 19
//                    Có 8 số nguyên tố
//
// Bắt buộc: viết hàm  boolean laSoNguyenTo(int so)  và gọi nó trong main.
// ============================================================
void main() {
    int n;
    while (true) {
        String nhap = IO.readln("Nhập n (n > 1): ");
        if (nhap == null) {
            return;
        }
        try {
            n = Integer.parseInt(nhap.trim());
            if (n > 1) {
                break;
            }
            IO.println("n phải lớn hơn 1, nhập lại");
        } catch (NumberFormatException e) {
            IO.println(" Phải nhập số nguyên");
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
