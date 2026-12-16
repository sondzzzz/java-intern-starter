package vn.intern.phan2;

import vn.intern.phan2.model.Customer;
import vn.intern.phan2.model.Order;
import vn.intern.phan2.model.OrderItem;
import vn.intern.phan2.model.OrderStatus;
import vn.intern.phan2.repository.CustomerRepository;
import vn.intern.phan2.repository.InMemoryCustomerRepository;
import vn.intern.phan2.repository.InMemoryOrderRepository;
import vn.intern.phan2.repository.OrderRepository;
import vn.intern.phan2.service.OrderService;
import vn.intern.phan3.OrderCsvExporter;
import vn.intern.phan3.exception.InvalidOrderException;
import vn.intern.phan3.exception.OrderNotFoundException;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
    private final OrderCsvExporter orderCsvExporter = new OrderCsvExporter();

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
            } catch (OrderNotFoundException e) {
                IO.println("Không tìm thấy đơn hàng: " + e.getOrderCode());
            } catch (InvalidOrderException e) {
                IO.println("Đơn hàng không hợp lệ: " + e.getMessage());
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
        String orderCode = IO.readln("Mã đơn hàng: ");
        String customerCode = IO.readln("Mã khách hàng: ");

        List<OrderItem> items = new ArrayList<>();
        while (true) {
            String productCode = IO.readln("Mã sản phẩm: ").trim();
            if (productCode.isEmpty()) {
                break;
            }
            String productName = IO.readln("Tên sản phẩm: ");
            int quantity;
            BigDecimal unitPrice;
            try {
                quantity = Integer.parseInt(IO.readln("Số lượng: ").trim());
                unitPrice = new BigDecimal(IO.readln("Đơn giá: ").trim());
            } catch (NumberFormatException e) {
                IO.println("Số lượng và đơn giá phải là số, vui lòng nhập lại sản phẩm này.");
                continue;
            }
            items.add(new OrderItem(productCode, productName, quantity, unitPrice));
        }

        Order order = orderService.createOrder(orderCode, customerCode, items);
        IO.println("Đã tạo đơn: " + order);
        for (OrderItem item : order.getItems()) {
            IO.println("  - " + item);
        }
    }

    private void doiTrangThai() {
        // TODO: nhập mã đơn và trạng thái mới, gọi orderService.changeStatus(...)
        //       Gợi ý: OrderStatus.valueOf("PAID") đổi chuỗi sang enum
        String orderCode = IO.readln("Mã đơn hàng: ");
        String statusText = IO.readln("Trạng thái mới (PAID / SHIPPING / DONE / CANCELLED): ").trim().toUpperCase();

        OrderStatus next;
        try {
            next = OrderStatus.valueOf(statusText);
        } catch (IllegalArgumentException e) {
            IO.println("Trạng thái không hợp lệ");
            return;
        }

        orderService.changeStatus(orderCode, next);
        IO.println("Đã đổi trạng thái đơn " + orderCode.trim().toUpperCase() + " sang " + next.getLabel());
    }

    private void timKiem() {
        // TODO: menu con: tìm theo khoảng ngày / theo trạng thái / theo khách hàng
        //       Gợi ý: LocalDate.parse("2026-12-01") đổi chuỗi yyyy-MM-dd sang ngày
        IO.println("1. Tìm theo khoảng ngày");
        IO.println("2. Tìm theo trạng thái");
        IO.println("3. Tìm theo khách hàng");
        String chon = IO.readln("Chọn kiểu tìm kiếm: ").trim();

        List<Order> ketQua;
        switch (chon) {
            case "1" -> {
                LocalDate from;
                LocalDate to;
                try {
                    from = LocalDate.parse(IO.readln("Từ ngày (yyyy-MM-dd): ").trim());
                    to = LocalDate.parse(IO.readln("Đến ngày (yyyy-MM-dd): ").trim());
                } catch (DateTimeParseException e) {
                    IO.println("Ngày không hợp lệ (đúng dạng yyyy-MM-dd)");
                    return;
                }
                ketQua = orderService.searchByCreatedDate(from, to);
            }
            case "2" -> {
                String statusText = IO.readln("Trạng thái (NEW / PAID / SHIPPING / DONE / CANCELLED): ").trim().toUpperCase();
                OrderStatus status;
                try {
                    status = OrderStatus.valueOf(statusText);
                } catch (IllegalArgumentException e) {
                    IO.println("Trạng thái không hợp lệ");
                    return;
                }
                ketQua = orderService.searchByStatus(status);
            }
            case "3" -> {
                String customerCode = IO.readln("Mã khách hàng: ");
                ketQua = orderService.searchByCustomer(customerCode);
            }
            default -> {
                IO.println("Lựa chọn không hợp lệ");
                return;
            }
        }

        if (ketQua.isEmpty()) {
            IO.println("Không tìm thấy đơn hàng nào");
            return;
        }
        for (Order o : ketQua) {
            IO.println(o);
        }

        Path output = Path.of("export/orders-search.csv");
        try {
            orderCsvExporter.export(ketQua, output);
            IO.println("Đã xuất ra file: " + output);
        } catch (IOException e) {
            IO.println("Lỗi ghi file CSV: " + e.getMessage());
        }
    }

    private void thongKe() {
        // TODO: in doanh thu theo khách hàng và top 5 sản phẩm
        IO.println("--- Doanh thu theo khách hàng ---");
        Map<String, BigDecimal> doanhThu = orderService.revenueByCustomer();
        if (doanhThu.isEmpty()) {
            IO.println("Chưa có dữ liệu doanh thu");
        } else {
            for (String maKH : doanhThu.keySet()) {
                IO.println(maKH + ": " + doanhThu.get(maKH));
            }
        }

        IO.println("--- Top 5 sản phẩm bán chạy ---");
        Map<String, Integer> top5 = orderService.top5Products();
        if (top5.isEmpty()) {
            IO.println("Chưa có dữ liệu sản phẩm");
        } else {
            for (String maSP : top5.keySet()) {
                IO.println(maSP + ": " + top5.get(maSP));
            }
        }
    }
}
