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
    private final String productCode;
    private final String productName;
    private final int quantity;
    private final BigDecimal unitPrice;

    // TODO: constructor

    public OrderItem(String productCode, String productName, int quantity, BigDecimal unitPrice) {
        if (productCode == null || productCode.isBlank()) {
            throw new IllegalArgumentException("Mã sản phẩm không được để trống");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Số lượng phải lớn hơn 0");
        }
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Đơn giá không được âm");
        }
        this.productCode = productCode.trim().toUpperCase();
        this.productName = productName == null ? "" : productName.trim();
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public OrderItem(Long id, String productCode, String productName, int quantity, BigDecimal unitPrice) {
        this.id = id;
        this.productCode = productCode;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    // TODO: getter

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProductCode() {
        return productCode;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getAmount() {
        // TODO: quantity x unitPrice
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    @Override
    public String toString() {
        return productCode + " - " + productName + " x " + quantity + " x " + unitPrice + " = " + getAmount();
    }
}
