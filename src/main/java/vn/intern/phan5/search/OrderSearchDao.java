package vn.intern.phan5.search;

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
        throw new UnsupportedOperationException("TODO");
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
        throw new UnsupportedOperationException("TODO");
    }
}
