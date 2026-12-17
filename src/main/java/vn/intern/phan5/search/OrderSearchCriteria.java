package vn.intern.phan5.search;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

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
        if (fromDate == null || toDate == null) {
            throw new IllegalArgumentException("Từ ngày và đến ngày không được để trống");
        }
        if (fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("Từ ngày không được sau đến ngày");
        }
        if (toDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Đến ngày không được sau ngày hôm nay");
        }
        if (ChronoUnit.DAYS.between(fromDate, toDate) + 1 > 31) {
            throw new IllegalArgumentException("Khoảng tìm kiếm tối đa 31 ngày");
        }
        if (page < 0) {
            throw new IllegalArgumentException("Số trang phải lớn hơn hoặc bằng 0");
        }
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Kích thước trang phải từ 1 đến 100");
        }
    }
}
