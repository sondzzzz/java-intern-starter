package vn.intern.phan2.repository;

import vn.intern.phan2.model.Order;

import java.util.List;
import java.util.Optional;

/**
 * TODO - lưu đơn hàng trong bộ nhớ.
 * Làm giống hệt {@link InMemoryCustomerRepository}, khóa của Map là mã đơn hàng.
 */
public class InMemoryOrderRepository implements OrderRepository {

    // TODO: khai báo Map lưu dữ liệu

    @Override
    public void save(Order order) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public Optional<Order> findByCode(String orderCode) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public List<Order> findAll() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public boolean delete(String orderCode) {
        throw new UnsupportedOperationException("TODO");
    }
}
