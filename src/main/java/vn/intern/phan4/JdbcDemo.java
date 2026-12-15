package vn.intern.phan4;

import vn.intern.phan2.model.Customer;
import vn.intern.phan2.repository.CustomerRepository;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * MẪU - chạy thử kết nối Oracle.
 *
 * Chuẩn bị:
 *   1. docker compose up -d       (đợi log có "DATABASE IS READY TO USE!")
 *   2. Chạy sql/01_tao_bang.sql và sql/02_du_lieu_mau.sql
 *   3. Copy src/main/resources/db.properties.example thành db.properties
 *
 * Chạy: mvn -q compile exec:java -Dexec.mainClass=vn.intern.phan4.JdbcDemo
 */
public class JdbcDemo {

    public static void main(String[] args) throws SQLException {
        // 1. Kiểm tra kết nối
        try (Connection conn = Database.getConnection()) {
            IO.println("Kết nối OK: " + conn.getMetaData().getDatabaseProductVersion());
        }

        // 2. Dùng repository giống hệt Phần 2, chỉ khác là dữ liệu nằm trong Oracle
        CustomerRepository repo = new JdbcCustomerRepository();

        repo.save(new Customer("KH900", "Khách hàng chạy thử", "0900000000"));

        IO.println("Danh sách khách hàng trong DB:");
        for (Customer c : repo.findAll()) {
            IO.println("  " + c);
        }

        // 3. Thử SQL injection: chuỗi này nếu bị nối thẳng vào SQL sẽ trả về mọi dòng.
        //    Với PreparedStatement nó chỉ là một mã khách hàng lạ -> không tìm thấy.
        String tanCong = "' OR '1'='1";
        IO.println("Tìm với chuỗi tấn công: " + repo.findByCode(tanCong).isPresent());
    }
}
