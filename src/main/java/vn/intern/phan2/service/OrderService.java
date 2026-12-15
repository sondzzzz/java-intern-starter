package vn.intern.phan2.service;

import vn.intern.phan2.model.Order;
import vn.intern.phan2.model.OrderItem;
import vn.intern.phan2.model.OrderStatus;
import vn.intern.phan2.repository.CustomerRepository;
import vn.intern.phan2.repository.OrderRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * TODO - Nghiệp vụ đơn hàng. Đây là nơi chứa các QUY TẮC, còn repository chỉ lo lưu/đọc.
 *
 * Service nhận repository qua constructor (không tự new bên trong),
 * nên Phần 4 chỉ cần truyền JdbcOrderRepository vào là chạy được với Oracle.
 *
 * Phần 2: lỗi nghiệp vụ throw IllegalArgumentException / IllegalStateException.
 * Phần 3: đổi sang exception tự tạo (OrderNotFoundException, InvalidOrderException).
 */
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;

    public OrderService(OrderRepository orderRepository, CustomerRepository customerRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
    }

    /**
     * Tạo đơn hàng mới. Quy tắc:
     *  - Mã đơn chưa tồn tại.
     *  - Khách hàng phải tồn tại (customerRepository.findByCode).
     *  - Có ít nhất 1 item.
     */
    public Order createOrder(String orderCode, String customerCode, List<OrderItem> items) {
        throw new UnsupportedOperationException("TODO");
    }

    /** Đổi trạng thái. Không có đơn -> báo lỗi. Đổi sai luồng -> báo lỗi (xem OrderStatus.canChangeTo). */
    public void changeStatus(String orderCode, OrderStatus next) {
        throw new UnsupportedOperationException("TODO");
    }

    /** Đơn có ngày tạo từ đầu ngày "from" đến hết ngày "to" (lấy cả 2 ngày). Mới nhất lên trước. */
    public List<Order> searchByCreatedDate(LocalDate from, LocalDate to) {
        throw new UnsupportedOperationException("TODO");
    }

    public List<Order> searchByStatus(OrderStatus status) {
        throw new UnsupportedOperationException("TODO");
    }

    public List<Order> searchByCustomer(String customerCode) {
        throw new UnsupportedOperationException("TODO");
    }

    /** Doanh thu theo khách hàng: mã khách hàng -> tổng tiền các đơn (bỏ qua đơn CANCELLED). */
    public Map<String, BigDecimal> revenueByCustomer() {
        throw new UnsupportedOperationException("TODO");
    }

    /** 5 sản phẩm bán nhiều nhất: mã sản phẩm -> tổng số lượng, sắp xếp giảm dần. */
    public Map<String, Integer> top5Products() {
        throw new UnsupportedOperationException("TODO");
    }
}
