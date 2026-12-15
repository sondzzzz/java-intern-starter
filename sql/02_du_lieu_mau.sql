-- ============================================================
-- PHẦN 4 - DỮ LIỆU MẪU (chạy sau 01_tao_bang.sql)
-- ============================================================

INSERT INTO CUSTOMER (CUSTOMER_ID, CUSTOMER_CODE, FULL_NAME, PHONE)
VALUES (SEQ_CUSTOMER.NEXTVAL, 'KH001', 'Nguyễn Văn An', '0901234567');

INSERT INTO CUSTOMER (CUSTOMER_ID, CUSTOMER_CODE, FULL_NAME, PHONE)
VALUES (SEQ_CUSTOMER.NEXTVAL, 'KH002', 'Trần Thị Bình', '0912345678');

INSERT INTO CUSTOMER (CUSTOMER_ID, CUSTOMER_CODE, FULL_NAME, PHONE)
VALUES (SEQ_CUSTOMER.NEXTVAL, 'KH003', 'Lê Văn Cường', '0987654321');

COMMIT;

-- TODO: thêm vài đơn hàng và item mẫu sau khi tạo xong 2 bảng còn lại.
-- Thêm cả 1 đơn có CUSTOMER_ID không tồn tại để thấy "FK mềm" không chặn dữ liệu sai.
