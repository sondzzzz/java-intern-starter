package vn.intern.phan2.service;

import vn.intern.phan2.model.Order;
import vn.intern.phan2.model.OrderItem;
import vn.intern.phan2.model.OrderStatus;
import vn.intern.phan2.repository.CustomerRepository;
import vn.intern.phan2.repository.OrderRepository;
import vn.intern.phan3.exception.InvalidOrderException;
import vn.intern.phan3.exception.OrderNotFoundException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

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
        return createOrder(orderCode, customerCode, items, LocalDateTime.now());
    }

    public Order createOrder(String orderCode, String customerCode, List<OrderItem> items, LocalDateTime createdDate) {
        if (orderCode == null || orderCode.isBlank()) {
            throw new InvalidOrderException("Mã đơn hàng không được để trống");
        }
        String normalizedOrderCode = orderCode.trim().toUpperCase();
        if (orderRepository.findByCode(normalizedOrderCode).isPresent()) {
            throw new InvalidOrderException("Mã đơn hàng đã tồn tại: " + normalizedOrderCode);
        }
        if (customerCode == null || customerRepository.findByCode(customerCode).isEmpty()) {
            throw new InvalidOrderException("Không tìm thấy khách hàng: " + customerCode);
        }
        if (items == null || items.isEmpty()) {
            throw new InvalidOrderException("Đơn hàng phải có ít nhất 1 sản phẩm");
        }
        if (createdDate == null) {
            createdDate = LocalDateTime.now();
        }

        Order order = new Order(null, normalizedOrderCode, customerCode.trim().toUpperCase(),
                OrderStatus.NEW, createdDate);
        for (OrderItem item : items) {
            order.addItem(item);
        }
        orderRepository.save(order);
        return order;
    }

    /** Đổi trạng thái. Không có đơn -> báo lỗi. Đổi sai luồng -> báo lỗi (xem OrderStatus.canChangeTo). */
    public void changeStatus(String orderCode, OrderStatus next) {
        Optional<Order> found = orderRepository.findByCode(orderCode);
        if (found.isEmpty()) {
            throw new OrderNotFoundException(orderCode);
        }
        Order order = found.get();
        try {
            order.changeStatus(next);
        } catch (IllegalStateException e) {
            throw new InvalidOrderException(e.getMessage());
        }
        orderRepository.save(order);
    }

    /** Đơn có ngày tạo từ đầu ngày "from" đến hết ngày "to" (lấy cả 2 ngày). Mới nhất lên trước. */
    public List<Order> searchByCreatedDate(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new InvalidOrderException("Từ ngày và đến ngày không được để trống");
        }
        if (from.isAfter(to)) {
            throw new InvalidOrderException("Từ ngày không được lớn hơn đến ngày");
        }

        return orderRepository.findAll().stream()
                .filter(order -> !order.getCreatedDate().toLocalDate().isBefore(from))
                .filter(order -> !order.getCreatedDate().toLocalDate().isAfter(to))
                .sorted(Comparator.comparing(Order::getCreatedDate).reversed())
                .toList();
    }

    public List<Order> searchByStatus(OrderStatus status) {
        if (status == null) {
            throw new InvalidOrderException("Trạng thái không được để trống");
        }
        return orderRepository.findAll().stream()
                .filter(order -> order.getStatus() == status)
                .toList();
    }

    public List<Order> searchByCustomer(String customerCode) {
        if (customerCode == null || customerCode.isBlank()) {
            throw new InvalidOrderException("Mã khách hàng không được để trống");
        }
        String code = customerCode.trim().toUpperCase();
        return orderRepository.findAll().stream()
                .filter(order -> order.getCustomerCode().equalsIgnoreCase(code))
                .toList();
    }

    /** Doanh thu theo khách hàng: mã khách hàng -> tổng tiền các đơn (bỏ qua đơn CANCELLED). */
    public Map<String, BigDecimal> revenueByCustomer() {
        return orderRepository.findAll().stream()
                .filter(order -> order.getStatus() != OrderStatus.CANCELLED)
                .collect(Collectors.toMap(
                        Order::getCustomerCode,
                        Order::getTotalAmount,
                        BigDecimal::add,
                        LinkedHashMap::new));
    }

    /** 5 sản phẩm bán nhiều nhất: mã sản phẩm -> tổng số lượng, sắp xếp giảm dần. */
    public Map<String, Integer> top5Products() {
        Map<String, Integer> counts = orderRepository.findAll().stream()
                .filter(order -> order.getStatus() != OrderStatus.CANCELLED)
                .flatMap(order -> order.getItems().stream())
                .collect(Collectors.groupingBy(
                        OrderItem::getProductCode,
                        Collectors.summingInt(OrderItem::getQuantity)));

        return counts.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(5)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new));
    }
}
