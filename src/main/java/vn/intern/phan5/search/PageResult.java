package vn.intern.phan5.search;

import java.util.List;

/**
 * Kết quả có phân trang - đã khai báo sẵn.
 *
 * @param content       các dòng của trang hiện tại
 * @param page          trang hiện tại, bắt đầu từ 0
 * @param size          số dòng mỗi trang
 * @param totalElements tổng số dòng thỏa điều kiện (của tất cả các trang)
 */
public record PageResult<T>(List<T> content, int page, int size, long totalElements) {

    public int totalPages() {
        return (int) Math.ceil((double) totalElements / size);
    }
}
