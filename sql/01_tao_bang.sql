-- ============================================================
-- PHẦN 4 - TẠO BẢNG
-- Chạy bằng DBeaver / SQL Developer (đăng nhập user intern),
-- hoặc từ dòng lệnh:
--   docker exec -i -e NLS_LANG=AMERICAN_AMERICA.AL32UTF8 oracle-intern \
--       sqlplus -s intern/Intern123@//localhost/FREEPDB1 < sql/01_tao_bang.sql
--
-- QUY ƯỚC "FK MỀM":
--   SALE_ORDER.CUSTOMER_ID trỏ tới CUSTOMER.CUSTOMER_ID,
--   SALE_ORDER_ITEM.ORDER_ID trỏ tới SALE_ORDER.ORDER_ID,
--   nhưng KHÔNG tạo FOREIGN KEY constraint trên DB.
--   DB sẽ không tự chặn dữ liệu sai -> code Java phải tự kiểm tra.
--   Cột FK mềm vẫn phải có INDEX (để JOIN nhanh) và COMMENT (để người sau biết nó trỏ đi đâu).
-- ============================================================


-- ---------- MẪU: bảng CUSTOMER ----------

CREATE SEQUENCE SEQ_CUSTOMER START WITH 1 INCREMENT BY 1;

CREATE TABLE CUSTOMER (
    CUSTOMER_ID    NUMBER(19)      NOT NULL,
    CUSTOMER_CODE  VARCHAR2(20)    NOT NULL,
    FULL_NAME      VARCHAR2(200)   NOT NULL,
    PHONE          VARCHAR2(15),
    CREATED_DATE   DATE            DEFAULT SYSDATE NOT NULL,
    CONSTRAINT PK_CUSTOMER PRIMARY KEY (CUSTOMER_ID),
    CONSTRAINT UK_CUSTOMER_CODE UNIQUE (CUSTOMER_CODE)
);

COMMENT ON TABLE  CUSTOMER               IS 'Khách hàng';
COMMENT ON COLUMN CUSTOMER.CUSTOMER_CODE IS 'Mã khách hàng, ví dụ KH001';
COMMENT ON COLUMN CUSTOMER.PHONE         IS 'Số điện thoại, 10 số';


-- ---------- TODO: bảng SALE_ORDER ----------
-- Cột: ORDER_ID (PK), ORDER_CODE (unique), CUSTOMER_ID (FK mềm -> CUSTOMER),
--      STATUS, TOTAL_AMOUNT NUMBER(18,2), CREATED_DATE DATE
-- Nhớ: sequence SEQ_SALE_ORDER, index trên CUSTOMER_ID và CREATED_DATE,
--      COMMENT cho cột CUSTOMER_ID ghi rõ 'FK mềm -> CUSTOMER.CUSTOMER_ID'


-- ---------- TODO: bảng SALE_ORDER_ITEM ----------
-- Cột: ITEM_ID (PK), ORDER_ID (FK mềm -> SALE_ORDER), PRODUCT_CODE, PRODUCT_NAME,
--      QUANTITY NUMBER(10), UNIT_PRICE NUMBER(18,2), AMOUNT NUMBER(18,2)
-- Nhớ: sequence SEQ_SALE_ORDER_ITEM, index trên ORDER_ID và PRODUCT_CODE, COMMENT cho ORDER_ID
