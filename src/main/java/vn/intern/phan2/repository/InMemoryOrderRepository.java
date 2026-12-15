package vn.intern.phan2.repository;

import vn.intern.phan2.model.Order;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * TODO - lưu đơn hàng trong bộ nhớ.
 * Làm giống hệt {@link InMemoryCustomerRepository}, khóa của Map là mã đơn hàng.
 */
public class InMemoryOrderRepository implements OrderRepository {

    // TODO: khai báo Map lưu dữ liệu
    private final Map<String, Order> data = new LinkedHashMap<>();

    @Override
    public void save(Order order) {
        data.put(order.getOrderCode(), order);
    }

    @Override
    public Optional<Order> findByCode(String orderCode) {
        if (orderCode == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(data.get(orderCode.trim().toUpperCase()));
    }

    @Override
    public List<Order> findAll() {
        return new ArrayList<>(data.values());
    }

    @Override
    public boolean delete(String orderCode) {
        if (orderCode == null) {
            return false;
        }
        return data.remove(orderCode.trim().toUpperCase()) != null;
    }
}
