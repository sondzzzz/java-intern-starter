// ============================================================
// BÀI 3 - MẢNG
// Chạy:  java phan1-co-ban/Bai3_Mang.java
//
// Yêu cầu:
//   - Nhập số phần tử n, sau đó nhập lần lượt n số nguyên vào một mảng int[].
//   - In ra: tổng, số lớn nhất, số nhỏ nhất, trung bình cộng (2 chữ số thập phân).
//   - In mảng đã sắp xếp tăng dần.
//     TỰ VIẾT thuật toán sắp xếp (ví dụ bubble sort), KHÔNG dùng Arrays.sort.
//
// Ví dụ: nhập 5, 3, 9, 1, 4
//   Tổng: 22 | Lớn nhất: 9 | Nhỏ nhất: 1 | Trung bình: 4.40
//   Sau khi sắp xếp: 1 3 4 5 9
//
// Gợi ý: String.format("%.2f", soThapPhan) để làm tròn 2 chữ số.
// ============================================================

void main() {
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
