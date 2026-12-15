package vn.intern.phan2;

import vn.intern.phan2.model.Customer;
import vn.intern.phan2.repository.CustomerRepository;
import vn.intern.phan2.repository.InMemoryCustomerRepository;
import vn.intern.phan2.repository.InMemoryOrderRepository;
import vn.intern.phan2.repository.OrderRepository;
import vn.intern.phan2.service.OrderService;

/**
 * Chương trình quản lý đơn hàng (console).
 *
 * Chạy:  bấm nút Run cạnh hàm main trong IntelliJ
 *   hoặc: mvn -q compile exec:java -Dexec.mainClass=vn.intern.phan2.App
 *
 * Mục 1, 2 là MẪU đã làm sẵn. Mục 3 -> 6 là TODO.
 */
public class App {

    private final CustomerRepository customerRepository = new InMemoryCustomerRepository();
    private final OrderRepository orderRepository = new InMemoryOrderRepository();
    private final OrderService orderService = new OrderService(orderRepository, customerRepository);

    public static void main(String[] args) {
        new App().run();
    }

    void run() {
        taoDuLieuMau();
        while (true) {
            IO.println("");
            IO.println("===== QUẢN LÝ ĐƠN HÀNG =====");
            IO.println("1. Thêm khách hàng");
            IO.println("2. Danh sách khách hàng");
            IO.println("3. Tạo đơn hàng");
            IO.println("4. Đổi trạng thái đơn");
            IO.println("5. Tìm kiếm đơn hàng");
            IO.println("6. Thống kê");
            IO.println("0. Thoát");
            String chon = IO.readln("Chọn: ").trim();

            // Bắt lỗi ở một chỗ: chức năng nào lỗi cũng chỉ in thông báo, không làm chết chương trình
            try {
                switch (chon) {
                    case "1" -> themKhachHang();
                    case "2" -> danhSachKhachHang();
                    case "3" -> taoDonHang();
                    case "4" -> doiTrangThai();
                    case "5" -> timKiem();
                    case "6" -> thongKe();
                    case "0" -> {
                        IO.println("Tạm biệt!");
                        return;
                    }
                    default -> IO.println("Lựa chọn không hợp lệ");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                IO.println("Lỗi: " + e.getMessage());
            }
        }
    }

    // ---------- MẪU ----------

    private void themKhachHang() {
        String code = IO.readln("Mã khách hàng: ");
        if (customerRepository.findByCode(code).isPresent()) {
            IO.println("Mã khách hàng đã tồn tại");
            return;
        }
        String name = IO.readln("Họ tên: ");
        String phone = IO.readln("Số điện thoại: ");
        Customer customer = new Customer(code, name, phone); // sai dữ liệu thì constructor tự báo lỗi
        customerRepository.save(customer);
        IO.println("Đã thêm: " + customer);
    }

    private void danhSachKhachHang() {
        var list = customerRepository.findAll();
        if (list.isEmpty()) {
            IO.println("Chưa có khách hàng nào");
            return;
        }
        for (Customer c : list) {
            IO.println(c);
        }
    }

    private void taoDuLieuMau() {
        customerRepository.save(new Customer("KH001", "Nguyễn Văn An", "0901234567"));
        customerRepository.save(new Customer("KH002", "Trần Thị Bình", "0912345678"));
        customerRepository.save(new Customer("KH003", "Lê Văn Cường", "0987654321"));
    }

    // ---------- TODO ----------

    private void taoDonHang() {
        // TODO: nhập mã đơn, mã khách hàng, rồi nhập từng item (nhập mã SP rỗng để dừng),
        //       gọi orderService.createOrder(...) và in đơn vừa tạo
        IO.println("TODO");
    }

    private void doiTrangThai() {
        // TODO: nhập mã đơn và trạng thái mới, gọi orderService.changeStatus(...)
        //       Gợi ý: OrderStatus.valueOf("PAID") đổi chuỗi sang enum
        IO.println("TODO");
    }

    private void timKiem() {
        // TODO: menu con: tìm theo khoảng ngày / theo trạng thái / theo khách hàng
        //       Gợi ý: LocalDate.parse("2026-12-01") đổi chuỗi yyyy-MM-dd sang ngày
        IO.println("TODO");
    }

    private void thongKe() {
        // TODO: in doanh thu theo khách hàng và top 5 sản phẩm
        IO.println("TODO");
    }
}
