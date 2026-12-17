package vn.intern.phan5;

import vn.intern.phan2.model.Customer;
import vn.intern.phan2.model.Order;
import vn.intern.phan2.model.OrderItem;
import vn.intern.phan2.repository.CustomerRepository;
import vn.intern.phan2.repository.OrderRepository;
import vn.intern.phan4.Database;
import vn.intern.phan4.JdbcCustomerRepository;
import vn.intern.phan4.JdbcOrderRepository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Chứng minh transaction khi tạo đơn hàng:
 * nếu item thứ 2 bị lỗi thì cả đơn hàng lẫn item thứ 1 đều được rollback.
 */
public class OrderTransactionDemo {

    public static void main(String[] args) throws SQLException {
        CustomerRepository customerRepo = new JdbcCustomerRepository();
        customerRepo.save(new Customer("KH001", "Nguyễn Văn An", "0901234567"));

        OrderRepository orderRepo = new JdbcOrderRepository();
        orderRepo.delete("DH_TX_LOI");

        Order order = new Order("DH_TX_LOI", "KH001");
        order.addItem(new OrderItem("SP_TX_1", "Áo thun hợp lệ", 2, BigDecimal.valueOf(150000)));
        order.addItem(new OrderItem("SP_LOI_QUA_20_KY_TU_12345", "Sản phẩm cố ý lỗi", 1, BigDecimal.valueOf(200000)));

        try {
            orderRepo.save(order);
            IO.println("Đã lưu đơn hàng DH_TX_LOI");
        } catch (RuntimeException e) {
            String detail = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
            IO.println("Có lỗi ở item thứ 2, đã rollback: " + detail);
        }

        try (Connection conn = Database.getConnection()) {
            IO.println("Số đơn DH_TX_LOI trong DB: " + countBySql(conn,
                    "SELECT COUNT(*) FROM SALE_ORDER WHERE ORDER_CODE = 'DH_TX_LOI'"));
            IO.println("Số dòng item SP_TX_1 trong DB: " + countBySql(conn,
                    "SELECT COUNT(*) FROM SALE_ORDER_ITEM WHERE PRODUCT_CODE = 'SP_TX_1'"));
        }
    }

    private static int countBySql(Connection conn, String sql) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
