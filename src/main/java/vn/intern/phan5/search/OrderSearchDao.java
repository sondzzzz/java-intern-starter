package vn.intern.phan5.search;

import vn.intern.phan4.Database;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * TODO - tìm kiếm đơn hàng bằng 2 cách. Hai cách phải trả về KẾT QUẢ GIỐNG HỆT NHAU.
 *
 * Quy tắc chung:
 *  - Gọi criteria.validate() trước khi query.
 *  - Lọc ngày:  CREATED_DATE >= fromDate  AND  CREATED_DATE < (toDate + 1 ngày)
 *    (viết như vậy để lấy trọn ngày toDate, kể cả đơn tạo lúc 23:59:59)
 *  - LEFT JOIN CUSTOMER để đơn "mồ côi" vẫn hiện ra.
 *  - Lọc productCode bằng EXISTS, không JOIN với SALE_ORDER_ITEM (JOIN sẽ làm một đơn hiện nhiều lần).
 *  - Sắp xếp: CREATED_DATE DESC, ORDER_ID DESC (thêm ORDER_ID để thứ tự không bị đổi giữa các lần chạy).
 *  - Phân trang: OFFSET ? ROWS FETCH NEXT ? ROWS ONLY, kèm 1 câu COUNT(*) lấy totalElements.
 *  - Mọi giá trị đều qua dấu ?. SQL được ghép động theo trường nào có nhập, nhưng giá trị thì không.
 */
public class OrderSearchDao {

    /** Cách 1: viết câu SQL trong Java, chạy bằng PreparedStatement. */
    public PageResult<OrderSummary> searchBySql(OrderSearchCriteria criteria) {
        if (criteria == null) {
            throw new IllegalArgumentException("Điều kiện tìm kiếm không được để trống");
        }
        criteria.validate();

        StringBuilder where = new StringBuilder(" WHERE o.CREATED_DATE >= ? AND o.CREATED_DATE < ? ");
        List<Object> params = new ArrayList<>();
        params.add(Date.valueOf(criteria.fromDate()));
        params.add(Date.valueOf(criteria.toDate().plusDays(1)));

        if (criteria.orderCode() != null && !criteria.orderCode().isBlank()) {
            where.append("AND UPPER(o.ORDER_CODE) LIKE ? ");
            params.add(criteria.orderCode().trim().toUpperCase() + "%");
        }
        if (criteria.status() != null && !criteria.status().isBlank()) {
            where.append("AND o.STATUS = ? ");
            params.add(criteria.status().trim().toUpperCase());
        }
        if (criteria.productCode() != null && !criteria.productCode().isBlank()) {
            where.append("AND EXISTS (SELECT 1 FROM SALE_ORDER_ITEM i WHERE i.ORDER_ID = o.ORDER_ID AND i.PRODUCT_CODE = ?) ");
            params.add(criteria.productCode().trim().toUpperCase());
        }

        String countSql = "SELECT COUNT(*) FROM SALE_ORDER o" + where;
        String dataSql = "SELECT o.ORDER_ID, o.ORDER_CODE, c.CUSTOMER_CODE, c.FULL_NAME, "
                + "o.STATUS, o.TOTAL_AMOUNT, "
                + "(SELECT COUNT(*) FROM SALE_ORDER_ITEM i WHERE i.ORDER_ID = o.ORDER_ID) AS ITEM_COUNT, "
                + "o.CREATED_DATE "
                + "FROM SALE_ORDER o "
                + "LEFT JOIN CUSTOMER c ON o.CUSTOMER_ID = c.CUSTOMER_ID"
                + where
                + "ORDER BY o.CREATED_DATE DESC, o.ORDER_ID DESC "
                + "OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";

        try (Connection conn = Database.getConnection()) {
            long totalElements;
            try (PreparedStatement psCount = conn.prepareStatement(countSql)) {
                bindParams(psCount, params);
                try (ResultSet rs = psCount.executeQuery()) {
                    rs.next();
                    totalElements = rs.getLong(1);
                }
            }

            if (totalElements == 0) {
                return new PageResult<>(List.of(), criteria.page(), criteria.size(), 0);
            }

            List<OrderSummary> content = new ArrayList<>();
            try (PreparedStatement psData = conn.prepareStatement(dataSql)) {
                bindParams(psData, params);
                psData.setLong(params.size() + 1, (long) criteria.page() * criteria.size());
                psData.setInt(params.size() + 2, criteria.size());
                try (ResultSet rs = psData.executeQuery()) {
                    while (rs.next()) {
                        content.add(mapRow(rs));
                    }
                }
            }

            return new PageResult<>(content, criteria.page(), criteria.size(), totalElements);
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi tìm kiếm đơn hàng", e);
        }
    }

    private void bindParams(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            Object val = params.get(i);
            if (val instanceof Date d) {
                ps.setDate(i + 1, d);
            } else {
                ps.setString(i + 1, (String) val);
            }
        }
    }

    private OrderSummary mapRow(ResultSet rs) throws SQLException {
        return new OrderSummary(
                rs.getLong("ORDER_ID"),
                rs.getString("ORDER_CODE"),
                rs.getString("CUSTOMER_CODE"),
                rs.getString("FULL_NAME"),
                rs.getString("STATUS"),
                rs.getBigDecimal("TOTAL_AMOUNT"),
                rs.getInt("ITEM_COUNT"),
                rs.getObject("CREATED_DATE", LocalDateTime.class));
    }

    /**
     * Cách 2: gọi PKG_ORDER_SEARCH.SEARCH_ORDERS (sql/03_pkg_order_search.sql) bằng CallableStatement.
     *
     * Gợi ý:
     *   CallableStatement cs = conn.prepareCall("{call PKG_ORDER_SEARCH.SEARCH_ORDERS(?,?,?,?,?,?,?,?,?)}");
     *   cs.registerOutParameter(8, Types.NUMERIC);           // o_total
     *   cs.registerOutParameter(9, Types.REF_CURSOR);        // o_cursor
     *   cs.execute();
     *   ResultSet rs = cs.getObject(9, ResultSet.class);
     */
    public PageResult<OrderSummary> searchByProcedure(OrderSearchCriteria criteria) {
        if (criteria == null) {
            throw new IllegalArgumentException("Điều kiện tìm kiếm không được để trống");
        }
        criteria.validate();

        String callSql = "{call PKG_ORDER_SEARCH.SEARCH_ORDERS(?,?,?,?,?,?,?,?,?)}";
        try (Connection conn = Database.getConnection();
             CallableStatement cs = conn.prepareCall(callSql)) {

            cs.setDate(1, Date.valueOf(criteria.fromDate()));
            cs.setDate(2, Date.valueOf(criteria.toDate()));
            setNullableString(cs, 3, criteria.orderCode());
            setNullableString(cs, 4, criteria.status());
            setNullableString(cs, 5, criteria.productCode());
            cs.setLong(6, (long) criteria.page() * criteria.size());
            cs.setInt(7, criteria.size());
            cs.registerOutParameter(8, Types.NUMERIC);
            cs.registerOutParameter(9, Types.REF_CURSOR);

            cs.execute();

            long totalElements = cs.getLong(8);
            List<OrderSummary> content = new ArrayList<>();
            try (ResultSet rs = cs.getObject(9, ResultSet.class)) {
                while (rs != null && rs.next()) {
                    content.add(mapRow(rs));
                }
            }

            return new PageResult<>(content, criteria.page(), criteria.size(), totalElements);
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi tìm kiếm đơn hàng bằng procedure", e);
        }
    }

    private void setNullableString(CallableStatement cs, int index, String value) throws SQLException {
        if (value == null || value.isBlank()) {
            cs.setNull(index, Types.VARCHAR);
        } else {
            cs.setString(index, value.trim().toUpperCase());
        }
    }
}
