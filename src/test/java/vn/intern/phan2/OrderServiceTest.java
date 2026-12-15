package vn.intern.phan2;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * TODO - test cho OrderService (Phần 3).
 *
 * Làm xong OrderService thì xóa dòng @Disabled và viết các test sau:
 *  - Tạo đơn hợp lệ -> tìm lại được theo mã, tổng tiền đúng
 *  - Tạo đơn trùng mã -> báo lỗi
 *  - Tạo đơn với khách hàng không tồn tại -> báo lỗi
 *  - Tạo đơn không có item -> báo lỗi
 *  - Đổi trạng thái NEW -> DONE -> báo lỗi
 *  - Tìm theo khoảng ngày: đơn tạo lúc 23:59:59 của ngày "to" vẫn phải có trong kết quả
 */
@Disabled("TODO Phần 3: bỏ dòng này khi bắt đầu viết test")
class OrderServiceTest {

    @Test
    void taoDon_hopLe_tongTienDung() {
        // TODO
    }
}
