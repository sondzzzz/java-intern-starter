package vn.intern.phan5;

import vn.intern.phan2.model.OrderStatus;
import vn.intern.phan4.Database;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * TODO - sinh dữ liệu lớn bằng batch.
 *
 * Yêu cầu:
 *  - Sinh 1.000 khách hàng, 100.000 đơn hàng có ngày tạo rải đều trong 12 tháng gần nhất,
 *    mỗi đơn 1-5 dòng item (khoảng 300.000 dòng).
 *  - TOTAL_AMOUNT của đơn phải bằng tổng AMOUNT của các item.
 *  - Cố ý tạo khoảng 1% đơn có CUSTOMER_ID không tồn tại (dữ liệu "mồ côi" của FK mềm).
 *
 * Làm 3 cách và ghi lại thời gian chạy (System.currentTimeMillis() trước và sau):
 *  1. Insert từng dòng, auto-commit bật              (thử với 1.000 đơn thôi, rất chậm)
 *  2. Insert từng dòng, commit 1 lần cuối
 *  3. ps.addBatch() mỗi dòng, cứ 1.000 dòng gọi ps.executeBatch() một lần, commit cuối
 *
 * Gợi ý: Random random = new Random(); random.nextInt(1, 6) cho số từ 1 đến 5.
 */
public class BatchInsertDemo {

    private static final int BATCH_SIZE = 1000;
    private static final int CUSTOMER_COUNT = 1000;
    private static final int BENCHMARK_ORDER_COUNT = 1000;
    private static final int FULL_ORDER_COUNT = 100_000;
    private static final long ORPHAN_CUSTOMER_ID = 999_999_999L;

    private static final String[] PRODUCT_CODES = {
            "SP001", "SP002", "SP003", "SP004", "SP005",
            "SP006", "SP007", "SP008", "SP009", "SP010",
            "SP011", "SP012", "SP013", "SP014", "SP015",
            "SP016", "SP017", "SP018", "SP019", "SP020"
    };

    private static final String[] PRODUCT_NAMES = {
            "Áo thun cơ bản", "Quần jean xanh", "Giày thể thao", "Áo sơ mi trắng", "Áo khoác gió",
            "Balo laptop", "Mũ lưỡi trai", "Tất cotton", "Thắt lưng da", "Ví da nam",
            "Quần kaki", "Váy midi", "Túi đeo chéo", "Kính mát", "Đồng hồ dây da",
            "Áo polo", "Quần short", "Dép sandal", "Áo len cổ lọ", "Khăn choàng"
    };

    private static final BigDecimal[] PRODUCT_PRICES = {
            BigDecimal.valueOf(150_000), BigDecimal.valueOf(450_000), BigDecimal.valueOf(890_000),
            BigDecimal.valueOf(320_000), BigDecimal.valueOf(550_000), BigDecimal.valueOf(620_000),
            BigDecimal.valueOf(120_000), BigDecimal.valueOf(50_000), BigDecimal.valueOf(280_000),
            BigDecimal.valueOf(350_000), BigDecimal.valueOf(380_000), BigDecimal.valueOf(490_000),
            BigDecimal.valueOf(290_000), BigDecimal.valueOf(250_000), BigDecimal.valueOf(1_200_000),
            BigDecimal.valueOf(240_000), BigDecimal.valueOf(210_000), BigDecimal.valueOf(180_000),
            BigDecimal.valueOf(420_000), BigDecimal.valueOf(160_000)
    };

    private static final OrderStatus[] STATUSES = OrderStatus.values();

    public static void main(String[] args) throws SQLException {
        List<Long> customerIds;
        try (Connection conn = Database.getConnection()) {
            IO.println("Đang dọn dữ liệu batch cũ (không ảnh hưởng KH001-KH008 và đơn mẫu)...");
            cleanupOldBatchData(conn);

            long tStartCust = System.currentTimeMillis();
            customerIds = insertCustomersBatch(conn, CUSTOMER_COUNT);
            long tEndCust = System.currentTimeMillis();
            IO.println("Đã tạo " + customerIds.size() + " khách hàng (KH_B0001..KH_B1000) bằng batch trong "
                    + (tEndCust - tStartCust) + " ms");
        }

        // So sánh 3 cách trên cùng 1.000 đơn hàng
        long t1Start = System.currentTimeMillis();
        int items1 = insertRowByRow(customerIds, BENCHMARK_ORDER_COUNT, "DH_C1_", true);
        long t1Ms = System.currentTimeMillis() - t1Start;
        IO.println("Cách 1 (từng dòng, auto-commit=true, 1.000 đơn / " + items1 + " item): " + t1Ms + " ms");

        long t2Start = System.currentTimeMillis();
        int items2 = insertRowByRow(customerIds, BENCHMARK_ORDER_COUNT, "DH_C2_", false);
        long t2Ms = System.currentTimeMillis() - t2Start;
        IO.println("Cách 2 (từng dòng, commit cuối, 1.000 đơn / " + items2 + " item): " + t2Ms + " ms");

        long t3Start = System.currentTimeMillis();
        int items3 = insertBatch(customerIds, BENCHMARK_ORDER_COUNT, "DH_C3_");
        long t3Ms = System.currentTimeMillis() - t3Start;
        IO.println("Cách 3 (batch 1.000 dòng, commit cuối, 1.000 đơn / " + items3 + " item): " + t3Ms + " ms");

        // Xóa các đơn benchmark để giữ DB sạch trước khi nạp 100.000 đơn
        try (Connection conn = Database.getConnection()) {
            deleteOrdersByPrefix(conn, "DH\\_C1\\_%");
            deleteOrdersByPrefix(conn, "DH\\_C2\\_%");
            deleteOrdersByPrefix(conn, "DH\\_C3\\_%");
        }

        // Nạp bộ dữ liệu lớn chính thức: 100.000 đơn bằng Cách 3
        long tFullStart = System.currentTimeMillis();
        int fullItems = insertBatch(customerIds, FULL_ORDER_COUNT, "DH_B");
        long tFullMs = System.currentTimeMillis() - tFullStart;
        IO.println("Nạp chính thức Cách 3 (100.000 đơn / " + fullItems + " item): " + tFullMs + " ms");

        try (Connection conn = Database.getConnection()) {
            verifyData(conn);
        }
    }

    private static void cleanupOldBatchData(Connection conn) throws SQLException {
        deleteOrdersByPrefix(conn, "DH\\_B%");
        deleteOrdersByPrefix(conn, "DH\\_C1\\_%");
        deleteOrdersByPrefix(conn, "DH\\_C2\\_%");
        deleteOrdersByPrefix(conn, "DH\\_C3\\_%");

        conn.setAutoCommit(false);
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM CUSTOMER WHERE CUSTOMER_CODE LIKE 'KH\\_B%' ESCAPE '\\'")) {
            ps.executeUpdate();
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        }
    }

    private static void deleteOrdersByPrefix(Connection conn, String likePattern) throws SQLException {
        conn.setAutoCommit(false);
        try {
            try (PreparedStatement psItems = conn.prepareStatement(
                    "DELETE FROM SALE_ORDER_ITEM WHERE ORDER_ID IN ("
                            + "SELECT ORDER_ID FROM SALE_ORDER WHERE ORDER_CODE LIKE ? ESCAPE '\\')")) {
                psItems.setString(1, likePattern);
                psItems.executeUpdate();
            }
            try (PreparedStatement psOrders = conn.prepareStatement(
                    "DELETE FROM SALE_ORDER WHERE ORDER_CODE LIKE ? ESCAPE '\\'")) {
                psOrders.setString(1, likePattern);
                psOrders.executeUpdate();
            }
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        }
    }

    private static List<Long> insertCustomersBatch(Connection conn, int count) throws SQLException {
        String sql = "INSERT INTO CUSTOMER (CUSTOMER_ID, CUSTOMER_CODE, FULL_NAME, PHONE) "
                + "VALUES (SEQ_CUSTOMER.NEXTVAL, ?, ?, ?)";
        conn.setAutoCommit(false);
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= count; i++) {
                ps.setString(1, String.format("KH_B%04d", i));
                ps.setString(2, "Khách hàng batch " + i);
                ps.setString(3, String.format("09%08d", i));
                ps.addBatch();
                if (i % BATCH_SIZE == 0) {
                    ps.executeBatch();
                }
            }
            if (count % BATCH_SIZE != 0) {
                ps.executeBatch();
            }
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        }

        List<Long> ids = new ArrayList<>(count);
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT CUSTOMER_ID FROM CUSTOMER WHERE CUSTOMER_CODE LIKE 'KH\\_B%' ESCAPE '\\' ORDER BY CUSTOMER_ID");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ids.add(rs.getLong(1));
            }
        }
        return ids;
    }

    private static int insertRowByRow(List<Long> customerIds, int orderCount, String codePrefix, boolean autoCommit)
            throws SQLException {
        String insertOrderSql = "INSERT INTO SALE_ORDER "
                + "(ORDER_ID, ORDER_CODE, CUSTOMER_ID, STATUS, TOTAL_AMOUNT, CREATED_DATE) "
                + "VALUES (SEQ_SALE_ORDER.NEXTVAL, ?, ?, ?, ?, ?)";
        String insertItemSql = "INSERT INTO SALE_ORDER_ITEM "
                + "(ITEM_ID, ORDER_ID, PRODUCT_CODE, PRODUCT_NAME, QUANTITY, UNIT_PRICE, AMOUNT) "
                + "VALUES (SEQ_SALE_ORDER_ITEM.NEXTVAL, ?, ?, ?, ?, ?, ?)";

        Random random = new Random(42);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime from = now.minusMonths(12);
        long spanSeconds = Math.max(1, ChronoUnit.SECONDS.between(from, now));
        int totalItems = 0;

        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(autoCommit);
            try (PreparedStatement psOrder = conn.prepareStatement(insertOrderSql, new String[]{"ORDER_ID"});
                 PreparedStatement psItem = conn.prepareStatement(insertItemSql)) {

                for (int i = 0; i < orderCount; i++) {
                    String orderCode = String.format("%s%06d", codePrefix, i + 1);
                    long customerId = (i % 100 == 0)
                            ? ORPHAN_CUSTOMER_ID
                            : customerIds.get(random.nextInt(customerIds.size()));
                    OrderStatus status = STATUSES[random.nextInt(STATUSES.length)];
                    Timestamp createdDate = Timestamp.valueOf(from.plusSeconds(random.nextLong(spanSeconds + 1)));

                    int itemCount = random.nextInt(1, 6);
                    int[] prodIdx = new int[itemCount];
                    int[] quantities = new int[itemCount];
                    BigDecimal[] amounts = new BigDecimal[itemCount];
                    BigDecimal totalAmount = BigDecimal.ZERO;

                    for (int k = 0; k < itemCount; k++) {
                        prodIdx[k] = random.nextInt(PRODUCT_CODES.length);
                        quantities[k] = random.nextInt(1, 6);
                        amounts[k] = PRODUCT_PRICES[prodIdx[k]].multiply(BigDecimal.valueOf(quantities[k]));
                        totalAmount = totalAmount.add(amounts[k]);
                    }

                    psOrder.setString(1, orderCode);
                    psOrder.setLong(2, customerId);
                    psOrder.setString(3, status.name());
                    psOrder.setBigDecimal(4, totalAmount);
                    psOrder.setTimestamp(5, createdDate);
                    psOrder.executeUpdate();

                    long orderId;
                    try (ResultSet keys = psOrder.getGeneratedKeys()) {
                        keys.next();
                        orderId = keys.getLong(1);
                    }

                    for (int k = 0; k < itemCount; k++) {
                        int p = prodIdx[k];
                        psItem.setLong(1, orderId);
                        psItem.setString(2, PRODUCT_CODES[p]);
                        psItem.setString(3, PRODUCT_NAMES[p]);
                        psItem.setInt(4, quantities[k]);
                        psItem.setBigDecimal(5, PRODUCT_PRICES[p]);
                        psItem.setBigDecimal(6, amounts[k]);
                        psItem.executeUpdate();
                        totalItems++;
                    }
                }

                if (!autoCommit) {
                    conn.commit();
                }
            } catch (SQLException e) {
                if (!autoCommit) {
                    conn.rollback();
                }
                throw e;
            }
        }
        return totalItems;
    }

    private static int insertBatch(List<Long> customerIds, int orderCount, String codePrefix) throws SQLException {
        String insertOrderSql = "INSERT INTO SALE_ORDER "
                + "(ORDER_ID, ORDER_CODE, CUSTOMER_ID, STATUS, TOTAL_AMOUNT, CREATED_DATE) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        String insertItemSql = "INSERT INTO SALE_ORDER_ITEM "
                + "(ITEM_ID, ORDER_ID, PRODUCT_CODE, PRODUCT_NAME, QUANTITY, UNIT_PRICE, AMOUNT) "
                + "VALUES (SEQ_SALE_ORDER_ITEM.NEXTVAL, ?, ?, ?, ?, ?, ?)";

        Random random = new Random(42);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime from = now.minusMonths(12);
        long spanSeconds = Math.max(1, ChronoUnit.SECONDS.between(from, now));
        int totalItems = 0;

        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psOrder = conn.prepareStatement(insertOrderSql);
                 PreparedStatement psItem = conn.prepareStatement(insertItemSql)) {

                int itemBatchCount = 0;

                for (int offset = 0; offset < orderCount; offset += BATCH_SIZE) {
                    int chunkSize = Math.min(BATCH_SIZE, orderCount - offset);
                    long[] orderIds = fetchOrderIds(conn, chunkSize);

                    for (int j = 0; j < chunkSize; j++) {
                        int orderIndex = offset + j;
                        long orderId = orderIds[j];
                        String orderCode = String.format("%s%06d", codePrefix, orderIndex + 1);
                        long customerId = (orderIndex % 100 == 0)
                                ? ORPHAN_CUSTOMER_ID
                                : customerIds.get(random.nextInt(customerIds.size()));
                        OrderStatus status = STATUSES[random.nextInt(STATUSES.length)];
                        Timestamp createdDate = Timestamp.valueOf(from.plusSeconds(random.nextLong(spanSeconds + 1)));

                        int itemCount = random.nextInt(1, 6);
                        BigDecimal totalAmount = BigDecimal.ZERO;

                        for (int k = 0; k < itemCount; k++) {
                            int p = random.nextInt(PRODUCT_CODES.length);
                            int quantity = random.nextInt(1, 6);
                            BigDecimal unitPrice = PRODUCT_PRICES[p];
                            BigDecimal amount = unitPrice.multiply(BigDecimal.valueOf(quantity));
                            totalAmount = totalAmount.add(amount);

                            psItem.setLong(1, orderId);
                            psItem.setString(2, PRODUCT_CODES[p]);
                            psItem.setString(3, PRODUCT_NAMES[p]);
                            psItem.setInt(4, quantity);
                            psItem.setBigDecimal(5, unitPrice);
                            psItem.setBigDecimal(6, amount);
                            psItem.addBatch();
                            itemBatchCount++;
                            totalItems++;

                            if (itemBatchCount == BATCH_SIZE) {
                                psItem.executeBatch();
                                itemBatchCount = 0;
                            }
                        }

                        psOrder.setLong(1, orderId);
                        psOrder.setString(2, orderCode);
                        psOrder.setLong(3, customerId);
                        psOrder.setString(4, status.name());
                        psOrder.setBigDecimal(5, totalAmount);
                        psOrder.setTimestamp(6, createdDate);
                        psOrder.addBatch();
                    }

                    psOrder.executeBatch();
                    if (itemBatchCount > 0) {
                        psItem.executeBatch();
                        itemBatchCount = 0;
                    }
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
        return totalItems;
    }

    private static long[] fetchOrderIds(Connection conn, int count) throws SQLException {
        long[] ids = new long[count];
        String sql = "SELECT SEQ_SALE_ORDER.NEXTVAL FROM (SELECT 1 FROM DUAL CONNECT BY LEVEL <= ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, count);
            try (ResultSet rs = ps.executeQuery()) {
                int idx = 0;
                while (rs.next() && idx < count) {
                    ids[idx++] = rs.getLong(1);
                }
            }
        }
        return ids;
    }

    private static void verifyData(Connection conn) throws SQLException {
        IO.println("--- Kiểm chứng dữ liệu trong Oracle ---");
        IO.println("Khách hàng batch (KH_B%): " + queryCount(conn,
                "SELECT COUNT(*) FROM CUSTOMER WHERE CUSTOMER_CODE LIKE 'KH\\_B%' ESCAPE '\\'"));
        IO.println("Khách hàng cũ (KH001-KH008): " + queryCount(conn,
                "SELECT COUNT(*) FROM CUSTOMER WHERE CUSTOMER_CODE BETWEEN 'KH001' AND 'KH008'"));
        IO.println("Đơn hàng batch (DH_B%): " + queryCount(conn,
                "SELECT COUNT(*) FROM SALE_ORDER WHERE ORDER_CODE LIKE 'DH\\_B%' ESCAPE '\\'"));
        IO.println("Dòng item (DH_B%): " + queryCount(conn,
                "SELECT COUNT(*) FROM SALE_ORDER_ITEM i JOIN SALE_ORDER o ON i.ORDER_ID = o.ORDER_ID "
                        + "WHERE o.ORDER_CODE LIKE 'DH\\_B%' ESCAPE '\\'"));
        IO.println("Đơn mồ côi (CUSTOMER_ID = " + ORPHAN_CUSTOMER_ID + "): " + queryCount(conn,
                "SELECT COUNT(*) FROM SALE_ORDER WHERE ORDER_CODE LIKE 'DH\\_B%' ESCAPE '\\' AND CUSTOMER_ID = "
                        + ORPHAN_CUSTOMER_ID));
        IO.println("Đơn lệch TOTAL_AMOUNT: " + queryCount(conn,
                "SELECT COUNT(*) FROM ("
                        + "SELECT o.ORDER_ID, o.TOTAL_AMOUNT, NVL(SUM(i.AMOUNT), 0) AS SUM_ITEM "
                        + "FROM SALE_ORDER o LEFT JOIN SALE_ORDER_ITEM i ON i.ORDER_ID = o.ORDER_ID "
                        + "WHERE o.ORDER_CODE LIKE 'DH\\_B%' ESCAPE '\\' "
                        + "GROUP BY o.ORDER_ID, o.TOTAL_AMOUNT "
                        + "HAVING o.TOTAL_AMOUNT <> NVL(SUM(i.AMOUNT), 0))"));
    }

    private static long queryCount(Connection conn, String sql) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getLong(1);
        }
    }
}
