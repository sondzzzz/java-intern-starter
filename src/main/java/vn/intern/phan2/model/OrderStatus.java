package vn.intern.phan2.model;

/**
 * MẪU - trạng thái đơn hàng.
 *
 * enum dùng khi một giá trị chỉ được nằm trong một danh sách cố định.
 * Dùng enum thay vì String để không bao giờ gõ nhầm, ví dụ "PIAD" thay vì "PAID".
 *
 * Luồng trạng thái hợp lệ:
 *   NEW -> PAID -> SHIPPING -> DONE
 *   NEW hoặc PAID -> CANCELLED (đã giao cho shipper thì không hủy được nữa)
 */
public enum OrderStatus {
    NEW("Mới tạo"),
    PAID("Đã thanh toán"),
    SHIPPING("Đang giao"),
    DONE("Hoàn thành"),
    CANCELLED("Đã hủy");

    private final String label;

    OrderStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * Kiểm tra có được chuyển từ trạng thái hiện tại sang trạng thái mới không.
     * Ví dụ: NEW.canChangeTo(PAID) = true, NEW.canChangeTo(DONE) = false
     */
    public boolean canChangeTo(OrderStatus next) {
        return switch (this) {
            case NEW -> next == PAID || next == CANCELLED;
            case PAID -> next == SHIPPING || next == CANCELLED;
            case SHIPPING -> next == DONE;
            case DONE, CANCELLED -> false;
        };
    }
}
