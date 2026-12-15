package vn.intern.phan2.model;

import java.math.BigDecimal;

/**
 * TODO - Một dòng sản phẩm trong đơn hàng.
 *
 * Làm theo mẫu {@link Customer}:
 *  1. Constructor nhận productCode, productName, quantity, unitPrice.
 *     Kiểm tra: productCode không trống, quantity > 0, unitPrice >= 0.
 *     Sai thì throw new IllegalArgumentException("...").
 *  2. Getter cho tất cả field.
 *  3. Hàm getAmount() trả về quantity x unitPrice.
 *  4. toString() in ra dạng: "SP001 - Áo thun x 2 x 150000 = 300000"
 *
 * Lưu ý: tiền luôn dùng BigDecimal, KHÔNG dùng double
 * (thử in 0.1 + 0.2 bằng double để thấy vì sao).
 *   Nhân:  unitPrice.multiply(BigDecimal.valueOf(quantity))
 */
public class OrderItem {

    private Long id;              // khóa chính trong DB (Phần 4)
    private String productCode;
    private String productName;
    private int quantity;
    private BigDecimal unitPrice;

    // TODO: constructor

    // TODO: getter

    public BigDecimal getAmount() {
        // TODO: quantity x unitPrice
        throw new UnsupportedOperationException("TODO");
    }
}
