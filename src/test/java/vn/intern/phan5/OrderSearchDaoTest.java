package vn.intern.phan5;

import org.junit.jupiter.api.Test;
import vn.intern.phan5.search.OrderSearchCriteria;
import vn.intern.phan5.search.OrderSearchDao;
import vn.intern.phan5.search.OrderSummary;
import vn.intern.phan5.search.PageResult;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class OrderSearchDaoTest {

    @Test
    void soSanh_chiLocKhoangNgay() {
        OrderSearchDao dao = new OrderSearchDao();
        LocalDate to = LocalDate.now();
        LocalDate from = to.minusDays(30);
        OrderSearchCriteria criteria = new OrderSearchCriteria(from, to, null, null, null, 0, 20);

        PageResult<OrderSummary> sqlResult = dao.searchBySql(criteria);
        PageResult<OrderSummary> procResult = dao.searchByProcedure(criteria);

        assertTrue(sqlResult.totalElements() > 0);
        assertEquals(sqlResult, procResult);
    }

    @Test
    void soSanh_locTheoMaDon() {
        OrderSearchDao dao = new OrderSearchDao();
        LocalDate to = LocalDate.now();
        LocalDate from = to.minusDays(30);
        OrderSearchCriteria criteria = new OrderSearchCriteria(from, to, "dh_b001", null, null, 0, 15);

        PageResult<OrderSummary> sqlResult = dao.searchBySql(criteria);
        PageResult<OrderSummary> procResult = dao.searchByProcedure(criteria);

        assertEquals(sqlResult, procResult);
    }

    @Test
    void soSanh_locTheoTrangThai() {
        OrderSearchDao dao = new OrderSearchDao();
        LocalDate to = LocalDate.now();
        LocalDate from = to.minusDays(30);
        OrderSearchCriteria criteria = new OrderSearchCriteria(from, to, null, "PAID", null, 1, 20);

        PageResult<OrderSummary> sqlResult = dao.searchBySql(criteria);
        PageResult<OrderSummary> procResult = dao.searchByProcedure(criteria);

        assertEquals(sqlResult, procResult);
    }

    @Test
    void soSanh_locTheoSanPham() {
        OrderSearchDao dao = new OrderSearchDao();
        LocalDate to = LocalDate.now();
        LocalDate from = to.minusDays(30);
        OrderSearchCriteria criteria = new OrderSearchCriteria(from, to, null, null, "SP001", 0, 20);

        PageResult<OrderSummary> sqlResult = dao.searchBySql(criteria);
        PageResult<OrderSummary> procResult = dao.searchByProcedure(criteria);

        assertEquals(sqlResult, procResult);
        Set<Long> ids = new HashSet<>();
        for (OrderSummary item : sqlResult.content()) {
            assertTrue(ids.add(item.orderId()));
        }
    }

    @Test
    void soSanh_locKetHopNhieuDieuKien() {
        OrderSearchDao dao = new OrderSearchDao();
        LocalDate to = LocalDate.now();
        LocalDate from = to.minusDays(30);
        OrderSearchCriteria criteria = new OrderSearchCriteria(from, to, "dh_b", "DONE", "SP002", 0, 25);

        PageResult<OrderSummary> sqlResult = dao.searchBySql(criteria);
        PageResult<OrderSummary> procResult = dao.searchByProcedure(criteria);

        assertEquals(sqlResult, procResult);
    }

    @Test
    void phanTrang_ghepTatCaCacTrang_duKhongTrungKhongSot() {
        OrderSearchDao dao = new OrderSearchDao();
        LocalDate to = LocalDate.now();
        LocalDate from = to.minusDays(30);

        PageResult<OrderSummary> firstPage = dao.searchBySql(
                new OrderSearchCriteria(from, to, "DH_B001", null, null, 0, 10));
        long total = firstPage.totalElements();
        int totalPages = firstPage.totalPages();

        List<OrderSummary> allSql = new ArrayList<>();
        List<OrderSummary> allProc = new ArrayList<>();
        Set<Long> uniqueIds = new HashSet<>();

        for (int pg = 0; pg < totalPages; pg++) {
            OrderSearchCriteria criteria = new OrderSearchCriteria(from, to, "DH_B001", null, null, pg, 10);
            PageResult<OrderSummary> sqlPage = dao.searchBySql(criteria);
            PageResult<OrderSummary> procPage = dao.searchByProcedure(criteria);
            assertEquals(sqlPage, procPage);
            for (OrderSummary s : sqlPage.content()) {
                assertTrue(uniqueIds.add(s.orderId()));
            }
            allSql.addAll(sqlPage.content());
            allProc.addAll(procPage.content());
        }

        assertEquals(total, allSql.size());
        assertEquals(total, uniqueIds.size());
        assertEquals(allSql, allProc);
    }

    @Test
    void validate_khoangNgayQua31Ngay_baoLoiCaHaiCach() {
        OrderSearchDao dao = new OrderSearchDao();
        LocalDate to = LocalDate.now();
        LocalDate from = to.minusDays(40);
        OrderSearchCriteria criteria = new OrderSearchCriteria(from, to, null, null, null, 0, 10);

        assertThrows(IllegalArgumentException.class, () -> dao.searchBySql(criteria));
        assertThrows(IllegalArgumentException.class, () -> dao.searchByProcedure(criteria));
    }
}
