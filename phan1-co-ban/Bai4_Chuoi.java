// ============================================================
// BÀI 4 - XỬ LÝ CHUỖI
// Chạy:  java phan1-co-ban/Bai4_Chuoi.java
//
// Nhập một câu bất kỳ, in ra:
//   1. Số từ trong câu (nhiều dấu cách liền nhau vẫn tính đúng)
//   2. Câu đảo ngược              "xin chao"   -> "oahc nix"
//   3. Có phải palindrome không   "Level"      -> có (không phân biệt hoa thường)
//   4. Viết hoa chữ cái đầu mỗi từ "  xin   CHÀO bạn" -> "Xin Chào Bạn"
//
// Mỗi ý viết thành một hàm riêng (khung đã có sẵn bên dưới).
// Gợi ý: trim(), split("\\s+"), toUpperCase(), toLowerCase(), StringBuilder
// ============================================================

void main() {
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
