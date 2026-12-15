package vn.intern.phan5.search;

import java.time.LocalDate;

/**
 * Điều kiện tìm kiếm đơn hàng - đã khai báo sẵn.
 *
 * record: cách viết gọn cho class chỉ chứa dữ liệu. Java tự sinh constructor,
 * getter (criteria.fromDate()), equals, hashCode, toString.
 *
 * Trường nào null nghĩa là không lọc theo trường đó.
 */
public record OrderSearchCriteria(
        LocalDate fromDate,     // bắt buộc
        LocalDate toDate,       // bắt buộc, lấy trọn ngày này
        String orderCode,       // tìm "bắt đầu bằng", không phân biệt hoa thường
        String status,
        String productCode,     // đơn có ít nhất 1 item mang mã này
        int page,               // bắt đầu từ 0
        int size                // số dòng mỗi trang, tối đa 100
) {

    /**
     * TODO - kiểm tra điều kiện trước khi query, sai thì throw IllegalArgumentException:
     *  - fromDate, toDate không null
     *  - fromDate <= toDate
     *  - toDate không sau ngày hôm nay
     *  - khoảng tìm kiếm tối đa 31 ngày (tính cả 2 đầu)
     *  - page >= 0, 1 <= size <= 100
     */
    public void validate() {
        // TODO
    }
}
