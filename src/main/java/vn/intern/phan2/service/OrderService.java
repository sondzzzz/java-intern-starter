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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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

        List<Order> result = new ArrayList<>();
        for (Order order : orderRepository.findAll()) {
            LocalDate createdDay = order.getCreatedDate().toLocalDate();
            if (!createdDay.isBefore(from) && !createdDay.isAfter(to)) {
                result.add(order);
            }
        }

        for (int i = 0; i < result.size() - 1; i++) {
            for (int j = 0; j < result.size() - 1 - i; j++) {
                if (result.get(j).getCreatedDate().isBefore(result.get(j + 1).getCreatedDate())) {
                    Order temp = result.get(j);
                    result.set(j, result.get(j + 1));
                    result.set(j + 1, temp);
                }
            }
        }
        return result;
    }

    public List<Order> searchByStatus(OrderStatus status) {
        if (status == null) {
            throw new InvalidOrderException("Trạng thái không được để trống");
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
            throw new InvalidOrderException("Mã khách hàng không được để trống");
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
            BigDecimal current = result.get(order.getCustomerCode());
            if (current == null) {
                current = BigDecimal.ZERO;
            }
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
                Integer current = counts.get(item.getProductCode());
                if (current == null) {
                    current = 0;
                }
                counts.put(item.getProductCode(), current + item.getQuantity());
            }
        }

        Map<String, Integer> top5 = new LinkedHashMap<>();
        for (int i = 0; i < 5 && !counts.isEmpty(); i++) {
            String bestCode = null;
            int bestQty = -1;
            for (String code : counts.keySet()) {
                if (counts.get(code) > bestQty) {
                    bestQty = counts.get(code);
                    bestCode = code;
                }
            }
            top5.put(bestCode, bestQty);
            counts.remove(bestCode);
        }
        return top5;
    }
}
