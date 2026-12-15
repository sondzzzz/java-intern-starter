package vn.intern.phan2;

import org.junit.jupiter.api.Test;
import vn.intern.phan2.model.Customer;
import vn.intern.phan2.model.OrderStatus;
import vn.intern.phan2.repository.InMemoryCustomerRepository;

import static org.junit.jupiter.api.Assertions.*;

/**
 * MẪU - unit test.
 *
 * Chạy: bấm nút Run cạnh tên class trong IntelliJ, hoặc: mvn test
 *
 * Mỗi test gồm 3 bước:
 *   1. Chuẩn bị dữ liệu
 *   2. Gọi hàm cần kiểm tra
 *   3. Kiểm tra kết quả bằng assertXxx
 * Viết OrderServiceTest theo cách này.
 */
class CustomerTest {

    @Test
    void taoKhachHang_hopLe_maDuocVietHoaVaBoKhoangTrang() {
        Customer c = new Customer("  kh001 ", "Nguyễn Văn An", "0901234567");

        assertEquals("KH001", c.getCode());
        assertNotNull(c.getCreatedDate());
    }

    @Test
    void taoKhachHang_thieuTen_baoLoi() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> new Customer("KH001", "  ", "0901234567"));

        assertEquals("Tên khách hàng không được để trống", ex.getMessage());
    }

    @Test
    void timKhachHang_khongPhanBietHoaThuong() {
        InMemoryCustomerRepository repo = new InMemoryCustomerRepository();
        repo.save(new Customer("KH001", "Nguyễn Văn An", "0901234567"));

        assertTrue(repo.findByCode("kh001").isPresent());
        assertTrue(repo.findByCode("KH999").isEmpty());
    }

    @Test
    void trangThai_chiDuocDoiTheoDungLuong() {
        assertTrue(OrderStatus.NEW.canChangeTo(OrderStatus.PAID));
        assertFalse(OrderStatus.NEW.canChangeTo(OrderStatus.DONE));
        assertFalse(OrderStatus.SHIPPING.canChangeTo(OrderStatus.CANCELLED));
    }
}
