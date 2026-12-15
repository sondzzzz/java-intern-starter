package vn.intern.phan4;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * MẪU - mở kết nối tới Oracle.
 *
 * Thông tin kết nối đọc từ src/main/resources/db.properties
 * (copy từ db.properties.example), không viết cứng mật khẩu trong code.
 *
 * Mỗi lần gọi getConnection() là mở một kết nối MỚI. Dùng xong phải đóng,
 * nên luôn gọi trong try-with-resources:
 *
 *     try (Connection conn = Database.getConnection()) {
 *         ...
 *     }   // tới đây conn tự đóng
 *
 * Phần 5 sẽ thay DriverManager bằng connection pool (HikariCP).
 */
public final class Database {

    private static final Properties PROPS = loadProperties();

    private Database() {
        // class tiện ích, không cho tạo object
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                PROPS.getProperty("db.url"),
                PROPS.getProperty("db.user"),
                PROPS.getProperty("db.password"));
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream in = Database.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException(
                        "Không tìm thấy db.properties. Hãy copy src/main/resources/db.properties.example "
                                + "thành db.properties rồi sửa thông tin kết nối.");
            }
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Không đọc được db.properties", e);
        }
        return props;
    }
}
