package vn.intern.phan2.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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
    private String orderCode;
    private String customerCode;
    private OrderStatus status;
    private LocalDateTime createdDate;
    private final List<OrderItem> items = new ArrayList<>();

    // TODO: constructor

    // TODO: getter

    public void addItem(OrderItem item) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public BigDecimal getTotalAmount() {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public void changeStatus(OrderStatus next) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }
}
