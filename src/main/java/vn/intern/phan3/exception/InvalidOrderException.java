package vn.intern.phan3.exception;

/**
 * TODO - lỗi khi dữ liệu đơn hàng không hợp lệ
 * (trùng mã đơn, không có item, khách hàng không tồn tại, đổi trạng thái sai luồng...).
 *
 * Viết theo mẫu {@link OrderNotFoundException}: kế thừa RuntimeException,
 * có constructor nhận message.
 */
public class InvalidOrderException extends RuntimeException {
    // TODO
    public InvalidOrderException(String message) {
        super(message);
    }
}
