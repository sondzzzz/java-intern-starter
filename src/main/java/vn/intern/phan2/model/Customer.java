package vn.intern.phan2.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * MẪU - class Khách hàng đã viết sẵn.
 * Dựa vào class này để tự viết {@link Order} và {@link OrderItem}.
 *
 * Những điểm cần để ý:
 *  - Thuộc tính (field) để private: bên ngoài không sửa trực tiếp được (tính đóng gói).
 *  - Muốn đọc thì qua getter, muốn sửa thì qua setter (chỉ tạo setter cho thứ được phép sửa).
 *  - Constructor kiểm tra dữ liệu ngay khi tạo object, sai thì báo lỗi luôn.
 *  - equals/hashCode: hai khách hàng được coi là "bằng nhau" khi trùng mã.
 *  - toString: để in object ra màn hình cho dễ đọc.
 */
public class Customer {

    private Long id;                 // khóa chính trong DB (Phần 4 mới dùng), chưa lưu DB thì là null
    private final String code;       // mã khách hàng, ví dụ KH001 - không cho sửa nên để final
    private String fullName;
    private String phone;
    private final LocalDateTime createdDate;

    public Customer(String code, String fullName, String phone) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Mã khách hàng không được để trống");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Tên khách hàng không được để trống");
        }
        this.code = code.trim().toUpperCase();
        this.fullName = fullName.trim();
        this.phone = phone;
        this.createdDate = LocalDateTime.now();
    }

    /** Constructor dùng khi đọc dữ liệu có sẵn từ DB (Phần 4). */
    public Customer(Long id, String code, String fullName, String phone, LocalDateTime createdDate) {
        this.id = id;
        this.code = code;
        this.fullName = fullName;
        this.phone = phone;
        this.createdDate = createdDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Customer other)) return false;
        return Objects.equals(code, other.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    @Override
    public String toString() {
        return code + " - " + fullName + " - " + (phone == null ? "(chưa có SĐT)" : phone);
    }
}
