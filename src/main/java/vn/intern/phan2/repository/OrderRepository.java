package vn.intern.phan2.repository;

import vn.intern.phan2.model.Order;

import java.util.List;
import java.util.Optional;

/**
 * Interface lưu trữ đơn hàng - đã khai báo sẵn, KHÔNG sửa.
 *
 * Phần 2: cài đặt bằng {@link InMemoryOrderRepository}
 * Phần 4: cài đặt bằng vn.intern.phan4.JdbcOrderRepository
 */
public interface OrderRepository {

    void save(Order order);

    Optional<Order> findByCode(String orderCode);

    List<Order> findAll();

    /** Trả về true nếu xóa được, false nếu không có đơn này. */
    boolean delete(String orderCode);
}
