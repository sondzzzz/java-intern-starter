package vn.intern.phan2.repository;

import vn.intern.phan2.model.Customer;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * MẪU - lưu khách hàng trong bộ nhớ bằng Map.
 * Tắt chương trình là mất dữ liệu (Phần 4 sẽ lưu vào Oracle).
 *
 * Map<K, V> lưu theo cặp khóa -> giá trị. Ở đây: mã khách hàng -> Customer.
 * LinkedHashMap giữ đúng thứ tự thêm vào, HashMap thì không.
 *
 * Làm {@link InMemoryOrderRepository} theo đúng cách này.
 */
public class InMemoryCustomerRepository implements CustomerRepository {

    private final Map<String, Customer> data = new LinkedHashMap<>();

    @Override
    public void save(Customer customer) {
        data.put(customer.getCode(), customer);
    }

    @Override
    public Optional<Customer> findByCode(String code) {
        if (code == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(data.get(code.trim().toUpperCase()));
    }

    @Override
    public List<Customer> findAll() {
        // trả về bản sao, để bên ngoài sửa list cũng không ảnh hưởng dữ liệu bên trong
        return new ArrayList<>(data.values());
    }
}
