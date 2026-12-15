package vn.intern.phan4;

import vn.intern.phan2.model.Order;
import vn.intern.phan2.repository.OrderRepository;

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

    @Override
    public void save(Order order) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public Optional<Order> findByCode(String orderCode) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public List<Order> findAll() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public boolean delete(String orderCode) {
        throw new UnsupportedOperationException("TODO");
    }
}
