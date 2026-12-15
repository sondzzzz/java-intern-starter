package vn.intern.phan5;

import vn.intern.phan4.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * MẪU - transaction: nhiều câu lệnh, hoặc thành công hết, hoặc không câu nào được lưu.
 *
 * Chạy: mvn -q compile exec:java -Dexec.mainClass=vn.intern.phan5.TransactionMau
 *
 * Ví dụ: thêm 2 khách hàng, khách thứ 2 cố ý trùng mã với khách thứ 1 -> lỗi.
 * Nhờ rollback, khách thứ 1 cũng KHÔNG được lưu.
 *
 * Các bước:
 *  1. conn.setAutoCommit(false)   tắt tự động commit
 *  2. chạy các câu lệnh
 *  3. conn.commit()               tất cả OK thì lưu
 *  4. conn.rollback()             có lỗi thì hủy hết
 *
 * Lưu ý: mọi câu lệnh trong một transaction phải dùng CHUNG một Connection.
 */
public class TransactionMau {

    private static final String INSERT_SQL =
            "INSERT INTO CUSTOMER (CUSTOMER_ID, CUSTOMER_CODE, FULL_NAME, PHONE) "
                    + "VALUES (SEQ_CUSTOMER.NEXTVAL, ?, ?, ?)";

    public static void main(String[] args) throws SQLException {
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                insertCustomer(conn, "KH801", "Khách thứ nhất", "0900000001");
                insertCustomer(conn, "KH801", "Khách thứ hai trùng mã", "0900000002"); // lỗi ở đây
                conn.commit();
                IO.println("Đã lưu cả 2 khách hàng");
            } catch (SQLException e) {
                conn.rollback();
                IO.println("Có lỗi, đã rollback: " + e.getMessage());
            }
        }

        // Kiểm tra lại: KH801 không có trong DB
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM CUSTOMER WHERE CUSTOMER_CODE = 'KH801'");
             var rs = ps.executeQuery()) {
            rs.next();
            IO.println("Số khách KH801 trong DB: " + rs.getInt(1)); // mong đợi 0
        }
    }

    private static void insertCustomer(Connection conn, String code, String name, String phone) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(INSERT_SQL)) {
            ps.setString(1, code);
            ps.setString(2, name);
            ps.setString(3, phone);
            ps.executeUpdate();
        }
    }
}
