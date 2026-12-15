package vn.intern.phan2.service;

import vn.intern.phan2.model.Order;
import vn.intern.phan2.model.OrderItem;
import vn.intern.phan2.model.OrderStatus;
import vn.intern.phan2.repository.CustomerRepository;
import vn.intern.phan2.repository.OrderRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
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
        if (orderCode == null || orderCode.isBlank()) {
            throw new IllegalArgumentException("Mã đơn hàng không được để trống");
        }
        if (orderRepository.findByCode(orderCode).isPresent()) {
            throw new IllegalArgumentException("Mã đơn hàng đã tồn tại: " + orderCode.trim().toUpperCase());
        }
        if (customerCode == null || customerRepository.findByCode(customerCode).isEmpty()) {
            throw new IllegalArgumentException("Không tìm thấy khách hàng: " + customerCode);
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Đơn hàng phải có ít nhất 1 sản phẩm");
        }

        Order order = new Order(orderCode, customerCode);
        for (OrderItem item : items) {
            order.addItem(item);
        }
        orderRepository.save(order);
        return order;
    }

    /** Đổi trạng thái. Không có đơn -> báo lỗi. Đổi sai luồng -> báo lỗi (xem OrderStatus.canChangeTo). */
    public void changeStatus(String orderCode, OrderStatus next) {
        Order order = orderRepository.findByCode(orderCode)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng: " + orderCode));
        order.changeStatus(next);
        orderRepository.save(order);
    }

    /** Đơn có ngày tạo từ đầu ngày "from" đến hết ngày "to" (lấy cả 2 ngày). Mới nhất lên trước. */
    public List<Order> searchByCreatedDate(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Từ ngày và đến ngày không được để trống");
        }
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("Từ ngày không được lớn hơn đến ngày");
        }

        List<Order> result = new ArrayList<>();
        for (Order order : orderRepository.findAll()) {
            LocalDate createdDay = order.getCreatedDate().toLocalDate();
            if (!createdDay.isBefore(from) && !createdDay.isAfter(to)) {
                result.add(order);
            }
        }
        result.sort(Comparator.comparing(Order::getCreatedDate).reversed());
        return result;
    }

    public List<Order> searchByStatus(OrderStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Trạng thái không được để trống");
        }
        List<Order> result = new ArrayList<>();
        for (Order order : orderRepository.findAll()) {
            if (order.getStatus() == status) {
                result.add(order);
            }
        }
        return result;
    }

    public List<Order> searchByCustomer(String customerCode) {
        if (customerCode == null || customerCode.isBlank()) {
            throw new IllegalArgumentException("Mã khách hàng không được để trống");
        }
        String code = customerCode.trim().toUpperCase();
        List<Order> result = new ArrayList<>();
        for (Order order : orderRepository.findAll()) {
            if (order.getCustomerCode().equalsIgnoreCase(code)) {
                result.add(order);
            }
        }
        return result;
    }

    /** Doanh thu theo khách hàng: mã khách hàng -> tổng tiền các đơn (bỏ qua đơn CANCELLED). */
    public Map<String, BigDecimal> revenueByCustomer() {
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        for (Order order : orderRepository.findAll()) {
            if (order.getStatus() == OrderStatus.CANCELLED) {
                continue;
            }
            BigDecimal current = result.getOrDefault(order.getCustomerCode(), BigDecimal.ZERO);
            result.put(order.getCustomerCode(), current.add(order.getTotalAmount()));
        }
        return result;
    }

    /** 5 sản phẩm bán nhiều nhất: mã sản phẩm -> tổng số lượng, sắp xếp giảm dần. */
    public Map<String, Integer> top5Products() {
        Map<String, Integer> counts = new HashMap<>();
        for (Order order : orderRepository.findAll()) {
            if (order.getStatus() == OrderStatus.CANCELLED) {
                continue;
            }
            for (OrderItem item : order.getItems()) {
                int current = counts.getOrDefault(item.getProductCode(), 0);
                counts.put(item.getProductCode(), current + item.getQuantity());
            }
        }

        List<Map.Entry<String, Integer>> entries = new ArrayList<>(counts.entrySet());
        entries.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        Map<String, Integer> top5 = new LinkedHashMap<>();
        int limit = Math.min(5, entries.size());
        for (int i = 0; i < limit; i++) {
            Map.Entry<String, Integer> entry = entries.get(i);
            top5.put(entry.getKey(), entry.getValue());
        }
        return top5;
    }
}
