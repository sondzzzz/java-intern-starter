package vn.intern.phan2;

import org.junit.jupiter.api.Test;
import vn.intern.phan2.model.Customer;
import vn.intern.phan2.model.Order;
import vn.intern.phan2.model.OrderItem;
import vn.intern.phan2.model.OrderStatus;
import vn.intern.phan2.repository.InMemoryCustomerRepository;
import vn.intern.phan2.repository.InMemoryOrderRepository;
import vn.intern.phan2.service.OrderService;
import vn.intern.phan3.exception.InvalidOrderException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TODO - test cho OrderService (Phần 3).
 *
 * Làm xong OrderService thì xóa dòng @Disabled và viết các test sau:
 *  - Tạo đơn hợp lệ -> tìm lại được theo mã, tổng tiền đúng
 *  - Tạo đơn trùng mã -> báo lỗi
 *  - Tạo đơn với khách hàng không tồn tại -> báo lỗi
 *  - Tạo đơn không có item -> báo lỗi
 *  - Đổi trạng thái NEW -> DONE -> báo lỗi
 *  - Tìm theo khoảng ngày: đơn tạo lúc 23:59:59 của ngày "to" vẫn phải có trong kết quả
 */
class OrderServiceTest {

    @Test
    void taoDon_hopLe_tongTienDung() {
        InMemoryCustomerRepository customerRepo = new InMemoryCustomerRepository();
        customerRepo.save(new Customer("KH001", "Nguyễn Văn An", "0901234567"));
        InMemoryOrderRepository orderRepo = new InMemoryOrderRepository();
        OrderService service = new OrderService(orderRepo, customerRepo);
        List<OrderItem> items = List.of(
                new OrderItem("SP001", "Áo thun", 2, BigDecimal.valueOf(150000)),
                new OrderItem("SP002", "Quần jean", 1, BigDecimal.valueOf(250000)));

        Order order = service.createOrder("DH001", "KH001", items);

        assertTrue(orderRepo.findByCode("DH001").isPresent());
        assertEquals(BigDecimal.valueOf(550000), order.getTotalAmount());
    }

    @Test
    void taoDon_trungMa_baoLoi() {
        InMemoryCustomerRepository customerRepo = new InMemoryCustomerRepository();
        customerRepo.save(new Customer("KH001", "Nguyễn Văn An", "0901234567"));
        InMemoryOrderRepository orderRepo = new InMemoryOrderRepository();
        OrderService service = new OrderService(orderRepo, customerRepo);
        List<OrderItem> items = List.of(
                new OrderItem("SP001", "Áo thun", 1, BigDecimal.valueOf(150000)));
        service.createOrder("DH001", "KH001", items);

        assertThrows(InvalidOrderException.class,
                () -> service.createOrder("DH001", "KH001", items));
    }

    @Test
    void taoDon_khachHangKhongTonTai_baoLoi() {
        InMemoryCustomerRepository customerRepo = new InMemoryCustomerRepository();
        InMemoryOrderRepository orderRepo = new InMemoryOrderRepository();
        OrderService service = new OrderService(orderRepo, customerRepo);
        List<OrderItem> items = List.of(
                new OrderItem("SP001", "Áo thun", 1, BigDecimal.valueOf(150000)));

        assertThrows(InvalidOrderException.class,
                () -> service.createOrder("DH001", "KH999", items));
    }

    @Test
    void taoDon_khongCoItem_baoLoi() {
        InMemoryCustomerRepository customerRepo = new InMemoryCustomerRepository();
        customerRepo.save(new Customer("KH001", "Nguyễn Văn An", "0901234567"));
        InMemoryOrderRepository orderRepo = new InMemoryOrderRepository();
        OrderService service = new OrderService(orderRepo, customerRepo);

        assertThrows(InvalidOrderException.class,
                () -> service.createOrder("DH001", "KH001", List.of()));
    }

    @Test
    void doiTrangThai_newSangDone_baoLoi() {
        InMemoryCustomerRepository customerRepo = new InMemoryCustomerRepository();
        customerRepo.save(new Customer("KH001", "Nguyễn Văn An", "0901234567"));
        InMemoryOrderRepository orderRepo = new InMemoryOrderRepository();
        OrderService service = new OrderService(orderRepo, customerRepo);
        List<OrderItem> items = List.of(
                new OrderItem("SP001", "Áo thun", 1, BigDecimal.valueOf(150000)));
        service.createOrder("DH001", "KH001", items);

        assertThrows(InvalidOrderException.class,
                () -> service.changeStatus("DH001", OrderStatus.DONE));
    }

    @Test
    void timTheoKhoangNgay_baoGomCuoiNgayTo() {
        InMemoryCustomerRepository customerRepo = new InMemoryCustomerRepository();
        customerRepo.save(new Customer("KH001", "Nguyễn Văn An", "0901234567"));
        InMemoryOrderRepository orderRepo = new InMemoryOrderRepository();
        OrderService service = new OrderService(orderRepo, customerRepo);
        List<OrderItem> items = List.of(
                new OrderItem("SP001", "Áo thun", 1, BigDecimal.valueOf(150000)));
        service.createOrder("DH001", "KH001", items, LocalDateTime.of(2026, 12, 2, 23, 59, 59));

        List<Order> result = service.searchByCreatedDate(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 2));

        assertEquals(1, result.size());
        assertEquals("DH001", result.get(0).getOrderCode());
    }
}
