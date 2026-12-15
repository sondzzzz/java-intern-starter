package vn.intern.phan5.search;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Một dòng kết quả tìm kiếm - đã khai báo sẵn.
 * Đơn có CUSTOMER_ID không tồn tại thì customerCode, customerName là null.
 */
public record OrderSummary(
        long orderId,
        String orderCode,
        String customerCode,
        String customerName,
        String status,
        BigDecimal totalAmount,
        int itemCount,
        LocalDateTime createdDate
) {
}
