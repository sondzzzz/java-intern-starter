package vn.intern.phan2.repository;

import vn.intern.phan2.model.Customer;

import java.util.List;
import java.util.Optional;

/**
 * MẪU - interface: chỉ khai báo "làm được gì", chưa nói "làm thế nào".
 *
 * Có 2 cách cài đặt cho cùng interface này:
 *  - {@link InMemoryCustomerRepository}: lưu trong bộ nhớ (Phần 2)
 *  - vn.intern.phan4.JdbcCustomerRepository: lưu trong Oracle (Phần 4)
 * Code gọi tới chỉ biết interface, nên đổi cách lưu mà không phải sửa chỗ gọi.
 */
public interface CustomerRepository {

    /** Lưu khách hàng mới, hoặc cập nhật nếu đã có mã này. */
    void save(Customer customer);

    /** Optional: có thể có, có thể không. Không tìm thấy thì trả Optional.empty(), không trả null. */
    Optional<Customer> findByCode(String code);

    List<Customer> findAll();
}
