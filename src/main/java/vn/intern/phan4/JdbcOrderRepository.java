package vn.intern.phan4;

import vn.intern.phan2.model.Order;
import vn.intern.phan2.model.OrderItem;
import vn.intern.phan2.model.OrderStatus;
import vn.intern.phan2.repository.OrderRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * TODO - lưu đơn hàng vào Oracle, làm theo mẫu {@link JdbcCustomerRepository}.
 *
 * Lưu ý vì dùng FK mềm:
 *  - SALE_ORDER lưu CUSTOMER_ID (số), còn class Order lưu customerCode (mã).
 *    Khi lưu phải tìm CUSTOMER_ID từ mã; khi đọc thì JOIN với CUSTOMER để lấy lại mã.
 *  - DB không tự xóa item khi xóa đơn (không có ON DELETE CASCADE),
 *    nên delete() phải xóa SALE_ORDER_ITEM trước rồi mới xóa SALE_ORDER.
 *
 * Yêu cầu:
 *  - save(): insert SALE_ORDER rồi insert từng dòng SALE_ORDER_ITEM (TOTAL_AMOUNT = tổng tiền item).
 *  - findByCode(): trả về đơn kèm đầy đủ danh sách item.
 *  - findAll(): sắp xếp CREATED_DATE giảm dần.
 */
public class JdbcOrderRepository implements OrderRepository {

    private static final String SELECT_ORDER =
            "SELECT o.ORDER_ID, o.ORDER_CODE, NVL(c.CUSTOMER_CODE, 'N/A') AS CUSTOMER_CODE, "
                    + "o.STATUS, o.CREATED_DATE "
                    + "FROM SALE_ORDER o LEFT JOIN CUSTOMER c ON o.CUSTOMER_ID = c.CUSTOMER_ID ";

    @Override
    public void save(Order order) {
        if (findByCode(order.getOrderCode()).isPresent()) {
            update(order);
        } else {
            insert(order);
        }
    }

    @Override
    public Optional<Order> findByCode(String orderCode) {
        if (orderCode == null) {
            return Optional.empty();
        }
        String sql = SELECT_ORDER + "WHERE o.ORDER_CODE = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, orderCode.trim().toUpperCase());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Order order = mapOrderRow(rs);
                    loadItems(conn, order);
                    return Optional.of(order);
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi tìm đơn hàng " + orderCode, e);
        }
    }

    @Override
    public List<Order> findAll() {
        String sql = SELECT_ORDER + "ORDER BY o.CREATED_DATE DESC, o.ORDER_ID DESC";
        List<Order> result = new ArrayList<>();

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Order order = mapOrderRow(rs);
                loadItems(conn, order);
                result.add(order);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi lấy danh sách đơn hàng", e);
        }
        return result;
    }

    @Override
    public boolean delete(String orderCode) {
        if (orderCode == null) {
            return false;
        }
        String code = orderCode.trim().toUpperCase();

        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Long orderId = findOrderId(conn, code);
                if (orderId == null) {
                    conn.rollback();
                    return false;
                }

                try (PreparedStatement psItem = conn.prepareStatement(
                        "DELETE FROM SALE_ORDER_ITEM WHERE ORDER_ID = ?")) {
                    psItem.setLong(1, orderId);
                    psItem.executeUpdate();
                }

                boolean deleted;
                try (PreparedStatement psOrder = conn.prepareStatement(
                        "DELETE FROM SALE_ORDER WHERE ORDER_ID = ?")) {
                    psOrder.setLong(1, orderId);
                    deleted = psOrder.executeUpdate() > 0;
                }

                conn.commit();
                return deleted;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi xóa đơn hàng " + orderCode, e);
        }
    }

    private void insert(Order order) {
        String insertOrderSql = "INSERT INTO SALE_ORDER "
                + "(ORDER_ID, ORDER_CODE, CUSTOMER_ID, STATUS, TOTAL_AMOUNT, CREATED_DATE) "
                + "VALUES (SEQ_SALE_ORDER.NEXTVAL, ?, ?, ?, ?, ?)";
        String insertItemSql = "INSERT INTO SALE_ORDER_ITEM "
                + "(ITEM_ID, ORDER_ID, PRODUCT_CODE, PRODUCT_NAME, QUANTITY, UNIT_PRICE, AMOUNT) "
                + "VALUES (SEQ_SALE_ORDER_ITEM.NEXTVAL, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                long customerId = findCustomerId(conn, order.getCustomerCode());

                try (PreparedStatement psOrder = conn.prepareStatement(insertOrderSql, new String[]{"ORDER_ID"})) {
                    psOrder.setString(1, order.getOrderCode());
                    psOrder.setLong(2, customerId);
                    psOrder.setString(3, order.getStatus().name());
                    psOrder.setBigDecimal(4, order.getTotalAmount());
                    psOrder.setObject(5, order.getCreatedDate());
                    psOrder.executeUpdate();

                    try (ResultSet keys = psOrder.getGeneratedKeys()) {
                        if (keys.next()) {
                            order.setId(keys.getLong(1));
                        }
                    }
                }

                for (OrderItem item : order.getItems()) {
                    try (PreparedStatement psItem = conn.prepareStatement(insertItemSql, new String[]{"ITEM_ID"})) {
                        psItem.setLong(1, order.getId());
                        psItem.setString(2, item.getProductCode());
                        psItem.setString(3, item.getProductName());
                        psItem.setInt(4, item.getQuantity());
                        psItem.setBigDecimal(5, item.getUnitPrice());
                        psItem.setBigDecimal(6, item.getAmount());
                        psItem.executeUpdate();

                        try (ResultSet keys = psItem.getGeneratedKeys()) {
                            if (keys.next()) {
                                item.setId(keys.getLong(1));
                            }
                        }
                    }
                }

                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                order.setId(null);
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi thêm đơn hàng " + order.getOrderCode(), e);
        }
    }

    private void update(Order order) {
        String sql = "UPDATE SALE_ORDER SET STATUS = ?, TOTAL_AMOUNT = ? WHERE ORDER_CODE = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, order.getStatus().name());
            ps.setBigDecimal(2, order.getTotalAmount());
            ps.setString(3, order.getOrderCode());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi cập nhật đơn hàng " + order.getOrderCode(), e);
        }
    }

    private long findCustomerId(Connection conn, String customerCode) throws SQLException {
        String sql = "SELECT CUSTOMER_ID FROM CUSTOMER WHERE CUSTOMER_CODE = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customerCode.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("CUSTOMER_ID");
                }
            }
        }
        throw new IllegalArgumentException("Không tìm thấy khách hàng: " + customerCode);
    }

    private Long findOrderId(Connection conn, String orderCode) throws SQLException {
        String sql = "SELECT ORDER_ID FROM SALE_ORDER WHERE ORDER_CODE = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("ORDER_ID");
                }
                return null;
            }
        }
    }

    private void loadItems(Connection conn, Order order) throws SQLException {
        String sql = "SELECT ITEM_ID, PRODUCT_CODE, PRODUCT_NAME, QUANTITY, UNIT_PRICE "
                + "FROM SALE_ORDER_ITEM WHERE ORDER_ID = ? ORDER BY ITEM_ID";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, order.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    order.addItem(mapItemRow(rs));
                }
            }
        }
    }

    private Order mapOrderRow(ResultSet rs) throws SQLException {
        return new Order(
                rs.getLong("ORDER_ID"),
                rs.getString("ORDER_CODE"),
                rs.getString("CUSTOMER_CODE"),
                OrderStatus.valueOf(rs.getString("STATUS")),
                rs.getObject("CREATED_DATE", LocalDateTime.class));
    }

    private OrderItem mapItemRow(ResultSet rs) throws SQLException {
        return new OrderItem(
                rs.getLong("ITEM_ID"),
                rs.getString("PRODUCT_CODE"),
                rs.getString("PRODUCT_NAME"),
                rs.getInt("QUANTITY"),
                rs.getBigDecimal("UNIT_PRICE"));
    }
}
