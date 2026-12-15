package vn.intern.phan2.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * TODO - Đơn hàng.
 *
 * Một đơn hàng thuộc về một khách hàng (lưu mã khách hàng) và có nhiều dòng sản phẩm.
 *
 * Cần viết:
 *  1. Constructor nhận orderCode, customerCode.
 *     - orderCode, customerCode không được trống.
 *     - status mặc định là NEW, createdDate là thời điểm hiện tại.
 *  2. Getter cho các field. Riêng getItems() trả về bản chỉ-đọc:
 *         return List.copyOf(items);
 *     để bên ngoài không tự ý thêm/xóa item mà không qua addItem().
 *  3. addItem(OrderItem item): thêm một dòng sản phẩm.
 *  4. getTotalAmount(): tổng getAmount() của tất cả item.
 *  5. changeStatus(OrderStatus next): đổi trạng thái.
 *     Dùng status.canChangeTo(next), không hợp lệ thì throw IllegalStateException.
 *  6. toString().
 *
 * Phần 3, 4 sẽ cần thêm một constructor nhận đủ id, createdDate, status
 * (khi đọc từ file CSV hoặc từ DB), giống constructor thứ hai của Customer.
 */
public class Order {

    private Long id;                  // khóa chính trong DB (Phần 4)
    private final String orderCode;
    private final String customerCode;
    private OrderStatus status;
    private final LocalDateTime createdDate;
    private final List<OrderItem> items = new ArrayList<>();

    // TODO: constructor

    public Order(String orderCode, String customerCode) {
        if (orderCode == null || orderCode.isBlank()) {
            throw new IllegalArgumentException("Mã đơn hàng không được để trống");
        }
        if (customerCode == null || customerCode.isBlank()) {
            throw new IllegalArgumentException("Mã khách hàng không được để trống");
        }
        this.orderCode = orderCode.trim().toUpperCase();
        this.customerCode = customerCode.trim().toUpperCase();
        this.status = OrderStatus.NEW;
        this.createdDate = LocalDateTime.now();
    }

    public Order(Long id, String orderCode, String customerCode, OrderStatus status, LocalDateTime createdDate) {
        this.id = id;
        this.orderCode = orderCode;
        this.customerCode = customerCode;
        this.status = status;
        this.createdDate = createdDate;
    }

    // TODO: getter

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOrderCode() {
        return orderCode;
    }

    public String getCustomerCode() {
        return customerCode;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public List<OrderItem> getItems() {
        return List.copyOf(items);
    }

    public void addItem(OrderItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Sản phẩm không được để trống");
        }
        items.add(item);
    }

    public BigDecimal getTotalAmount() {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem item : items) {
            total = total.add(item.getAmount());
        }
        return total;
    }

    public void changeStatus(OrderStatus next) {
        if (!status.canChangeTo(next)) {
            throw new IllegalStateException("Không thể đổi trạng thái từ " + status + " sang " + next);
        }
        this.status = next;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Order other)) return false;
        return Objects.equals(orderCode, other.orderCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderCode);
    }

    @Override
    public String toString() {
        return orderCode + " - " + customerCode + " - " + status.getLabel() + " - " + getTotalAmount();
    }
}
