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
    BEGIN
        -- TODO 1: đếm tổng số đơn thỏa điều kiện, gán vào o_total
        --         SELECT COUNT(*) INTO o_total FROM SALE_ORDER o WHERE ...

        -- TODO 2: mở cursor lấy dữ liệu đã phân trang
        --         OPEN o_cursor FOR
        --             SELECT ... FROM SALE_ORDER o LEFT JOIN CUSTOMER c ON ...
        --             WHERE ...
        --             ORDER BY o.CREATED_DATE DESC, o.ORDER_ID DESC
        --             OFFSET p_offset ROWS FETCH NEXT p_limit ROWS ONLY;
        --
        -- Gợi ý lọc theo tham số có thể NULL:
        --   AND (p_status IS NULL OR o.STATUS = p_status)
        -- Gợi ý lọc theo sản phẩm (dùng EXISTS, không JOIN, để không bị nhân bản dòng):
        --   AND (p_product_code IS NULL OR EXISTS (
        --          SELECT 1 FROM SALE_ORDER_ITEM i
        --          WHERE i.ORDER_ID = o.ORDER_ID AND i.PRODUCT_CODE = p_product_code))
        NULL;
    END SEARCH_ORDERS;

END PKG_ORDER_SEARCH;
/
