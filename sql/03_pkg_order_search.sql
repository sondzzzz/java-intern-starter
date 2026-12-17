-- ============================================================
-- PHẦN 5 - STORED PROCEDURE TÌM KIẾM ĐƠN HÀNG
--
-- Procedure là đoạn code PL/SQL lưu sẵn trong DB, Java chỉ việc gọi tên.
-- Kết quả trả về qua tham số OUT kiểu SYS_REFCURSOR (giống một ResultSet).
--
-- Yêu cầu: kết quả phải GIỐNG HỆT câu SQL tìm kiếm viết trong Java (OrderSearchDao.searchBySql).
-- ============================================================

CREATE OR REPLACE PACKAGE PKG_ORDER_SEARCH AS

    PROCEDURE SEARCH_ORDERS (
        p_from_date    IN  DATE,
        p_to_date      IN  DATE,
        p_order_code   IN  VARCHAR2,   -- NULL = không lọc
        p_status       IN  VARCHAR2,   -- NULL = không lọc
        p_product_code IN  VARCHAR2,   -- NULL = không lọc
        p_offset       IN  NUMBER,     -- phân trang: bỏ qua bao nhiêu dòng
        p_limit        IN  NUMBER,     -- phân trang: lấy bao nhiêu dòng
        o_total        OUT NUMBER,     -- tổng số dòng thỏa điều kiện (chưa phân trang)
        o_cursor       OUT SYS_REFCURSOR
    );

END PKG_ORDER_SEARCH;
/

CREATE OR REPLACE PACKAGE BODY PKG_ORDER_SEARCH AS

    PROCEDURE SEARCH_ORDERS (
        p_from_date    IN  DATE,
        p_to_date      IN  DATE,
        p_order_code   IN  VARCHAR2,
        p_status       IN  VARCHAR2,
        p_product_code IN  VARCHAR2,
        p_offset       IN  NUMBER,
        p_limit        IN  NUMBER,
        o_total        OUT NUMBER,
        o_cursor       OUT SYS_REFCURSOR
    ) AS
        v_from_date    DATE          := TRUNC(p_from_date);
        v_to_date_next DATE          := TRUNC(p_to_date) + 1;
        v_order_code   VARCHAR2(100) := UPPER(TRIM(p_order_code));
        v_status       VARCHAR2(20)  := UPPER(TRIM(p_status));
        v_product_code VARCHAR2(20)  := UPPER(TRIM(p_product_code));
    BEGIN
        SELECT COUNT(*)
        INTO o_total
        FROM SALE_ORDER o
        WHERE o.CREATED_DATE >= v_from_date
          AND o.CREATED_DATE < v_to_date_next
          AND (v_order_code IS NULL OR UPPER(o.ORDER_CODE) LIKE v_order_code || '%')
          AND (v_status IS NULL OR o.STATUS = v_status)
          AND (v_product_code IS NULL OR EXISTS (
                SELECT 1 FROM SALE_ORDER_ITEM i
                WHERE i.ORDER_ID = o.ORDER_ID AND i.PRODUCT_CODE = v_product_code
          ));

        OPEN o_cursor FOR
            SELECT o.ORDER_ID,
                   o.ORDER_CODE,
                   c.CUSTOMER_CODE,
                   c.FULL_NAME,
                   o.STATUS,
                   o.TOTAL_AMOUNT,
                   (SELECT COUNT(*) FROM SALE_ORDER_ITEM i WHERE i.ORDER_ID = o.ORDER_ID) AS ITEM_COUNT,
                   o.CREATED_DATE
            FROM SALE_ORDER o
            LEFT JOIN CUSTOMER c ON o.CUSTOMER_ID = c.CUSTOMER_ID
            WHERE o.CREATED_DATE >= v_from_date
              AND o.CREATED_DATE < v_to_date_next
              AND (v_order_code IS NULL OR UPPER(o.ORDER_CODE) LIKE v_order_code || '%')
              AND (v_status IS NULL OR o.STATUS = v_status)
              AND (v_product_code IS NULL OR EXISTS (
                    SELECT 1 FROM SALE_ORDER_ITEM i
                    WHERE i.ORDER_ID = o.ORDER_ID AND i.PRODUCT_CODE = v_product_code
              ))
            ORDER BY o.CREATED_DATE DESC, o.ORDER_ID DESC
            OFFSET p_offset ROWS FETCH NEXT p_limit ROWS ONLY;
    END SEARCH_ORDERS;

END PKG_ORDER_SEARCH;
/
