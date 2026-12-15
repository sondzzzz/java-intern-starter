package vn.intern.phan3.exception;

/**
 * MẪU - exception tự tạo.
 *
 * Kế thừa RuntimeException nên không bắt buộc phải khai báo "throws" ở mọi hàm.
 * Đặt tên rõ nghĩa giúp người gọi biết chính xác lỗi gì và bắt riêng từng loại:
 *
 *     try {
 *         orderService.changeStatus("DH001", OrderStatus.PAID);
 *     } catch (OrderNotFoundException e) {
 *         IO.println("Không tìm thấy đơn: " + e.getOrderCode());
 *     }
 */
public class OrderNotFoundException extends RuntimeException {

    private final String orderCode;

    public OrderNotFoundException(String orderCode) {
        super("Không tìm thấy đơn hàng " + orderCode);
        this.orderCode = orderCode;
    }

    public String getOrderCode() {
        return orderCode;
    }
}
