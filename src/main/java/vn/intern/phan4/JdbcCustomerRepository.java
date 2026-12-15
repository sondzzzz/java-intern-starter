package vn.intern.phan4;

import vn.intern.phan2.model.Customer;
import vn.intern.phan2.repository.CustomerRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * MẪU - lưu khách hàng vào Oracle bằng JDBC.
 * Cùng interface CustomerRepository với bản InMemory ở Phần 2.
 *
 * 4 quy tắc bắt buộc khi viết JDBC:
 *  1. Luôn dùng PreparedStatement với dấu ? cho giá trị. KHÔNG BAO GIỜ nối chuỗi:
 *         "... WHERE CUSTOMER_CODE = '" + code + "'"     <- SAI, bị SQL injection
 *         "... WHERE CUSTOMER_CODE = ?"  + ps.setString   <- ĐÚNG
 *  2. Connection, PreparedStatement, ResultSet mở trong try-with-resources để tự đóng.
 *  3. Đọc từng dòng ResultSet rồi chuyển sang object Java (hàm mapRow).
 *  4. SQLException là lỗi "checked", interface không khai báo nên bọc lại thành RuntimeException.
 *
 * Làm JdbcOrderRepository theo đúng cách này.
 */
public class JdbcCustomerRepository implements CustomerRepository {

    private static final String SELECT_COLUMNS =
            "SELECT CUSTOMER_ID, CUSTOMER_CODE, FULL_NAME, PHONE, CREATED_DATE FROM CUSTOMER ";

    @Override
    public Optional<Customer> findByCode(String code) {
        String sql = SELECT_COLUMNS + "WHERE CUSTOMER_CODE = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, code.trim().toUpperCase()); // điền giá trị vào dấu ? thứ 1

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {                        // có dòng dữ liệu
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi tìm khách hàng " + code, e);
        }
    }

    @Override
    public List<Customer> findAll() {
        String sql = SELECT_COLUMNS + "ORDER BY CUSTOMER_CODE";
        List<Customer> result = new ArrayList<>();

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {                         // duyệt từng dòng
                result.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi lấy danh sách khách hàng", e);
        }
        return result;
    }

    @Override
    public void save(Customer customer) {
        if (findByCode(customer.getCode()).isPresent()) {
            update(customer);
        } else {
            insert(customer);
        }
    }

    private void insert(Customer customer) {
        String sql = "INSERT INTO CUSTOMER (CUSTOMER_ID, CUSTOMER_CODE, FULL_NAME, PHONE, CREATED_DATE) "
                + "VALUES (SEQ_CUSTOMER.NEXTVAL, ?, ?, ?, ?)";

        // new String[]{"CUSTOMER_ID"}: yêu cầu Oracle trả lại ID vừa sinh từ sequence
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, new String[]{"CUSTOMER_ID"})) {

            ps.setString(1, customer.getCode());
            ps.setString(2, customer.getFullName());
            ps.setString(3, customer.getPhone());
            ps.setObject(4, customer.getCreatedDate());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    customer.setId(keys.getLong(1));
                }
            }
            // Mặc định JDBC tự commit sau mỗi câu lệnh (auto-commit).
            // Phần 5 sẽ tắt auto-commit để gom nhiều câu vào một transaction.
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi thêm khách hàng " + customer.getCode(), e);
        }
    }

    private void update(Customer customer) {
        String sql = "UPDATE CUSTOMER SET FULL_NAME = ?, PHONE = ? WHERE CUSTOMER_CODE = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, customer.getFullName());
            ps.setString(2, customer.getPhone());
            ps.setString(3, customer.getCode());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi cập nhật khách hàng " + customer.getCode(), e);
        }
    }

    /** Chuyển dòng hiện tại của ResultSet thành object Customer. */
    private Customer mapRow(ResultSet rs) throws SQLException {
        return new Customer(
                rs.getLong("CUSTOMER_ID"),
                rs.getString("CUSTOMER_CODE"),
                rs.getString("FULL_NAME"),
                rs.getString("PHONE"),
                rs.getObject("CREATED_DATE", LocalDateTime.class));
    }
}
