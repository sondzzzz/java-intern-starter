package vn.intern.phan3;

import vn.intern.phan2.model.Customer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * MẪU - cùng một việc, viết bằng vòng lặp và bằng Stream API.
 *
 * Chạy: mvn -q compile exec:java -Dexec.mainClass=vn.intern.phan3.StreamMau
 *
 * Đọc Stream như một dây chuyền: lấy danh sách -> lọc -> biến đổi -> sắp xếp -> gom lại.
 * Viết lại các hàm tìm kiếm, thống kê trong OrderService theo cách này.
 */
public class StreamMau {

    public static void main(String[] args) {
        List<Customer> customers = List.of(
                new Customer("KH001", "Nguyễn Văn An", "0901234567"),
                new Customer("KH002", "Trần Thị Bình", "0912345678"),
                new Customer("KH003", "Nguyễn Thị Cúc", null),
                new Customer("KH004", "Lê Văn Dũng", "0987654321"));

        // Việc 1: lấy tên các khách họ Nguyễn có số điện thoại, sắp xếp theo tên

        // Cách 1: vòng lặp
        List<String> ketQua1 = new ArrayList<>();
        for (Customer c : customers) {
            if (c.getFullName().startsWith("Nguyễn") && c.getPhone() != null) {
                ketQua1.add(c.getFullName());
            }
        }
        ketQua1.sort(null);

        // Cách 2: Stream
        List<String> ketQua2 = customers.stream()
                .filter(c -> c.getFullName().startsWith("Nguyễn")) // giữ lại phần tử thỏa điều kiện
                .filter(c -> c.getPhone() != null)
                .map(Customer::getFullName)                        // Customer -> String
                .sorted()
                .toList();

        IO.println("Vòng lặp: " + ketQua1);
        IO.println("Stream  : " + ketQua2);
        IO.println("Giống nhau: " + ketQua1.equals(ketQua2));

        // Việc 2: đếm số khách theo họ (chữ đầu tiên của họ tên) -> groupingBy
        Map<String, Long> demTheoHo = customers.stream()
                .collect(Collectors.groupingBy(
                        c -> c.getFullName().split(" ")[0],
                        Collectors.counting()));
        IO.println("Số khách theo họ: " + demTheoHo);
    }
}
