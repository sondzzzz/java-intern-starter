package vn.intern.phan5;

import vn.intern.phan5.search.OrderSearchCriteria;
import vn.intern.phan5.search.OrderSearchDao;
import vn.intern.phan5.search.OrderSummary;
import vn.intern.phan5.search.PageResult;

import java.time.LocalDate;

/**
 * Đo thời gian chạy 1.000 lần tìm kiếm để so sánh DriverManager và HikariCP.
 */
public class ConnectionPoolBenchmark {

    private static final int ITERATIONS = 1000;

    public static void main(String[] args) {
        OrderSearchDao dao = new OrderSearchDao();
        LocalDate today = LocalDate.now();
        OrderSearchCriteria criteria = new OrderSearchCriteria(
                today.minusDays(30), today, "DH_B001", null, null, 0, 20);

        // Chạy 1 lần làm nóng để bỏ qua thời gian nạp driver và chuẩn bị plan lần đầu
        PageResult<OrderSummary> warmup = dao.searchBySql(criteria);
        long expectedTotal = warmup.totalElements();

        long start = System.currentTimeMillis();
        for (int i = 0; i < ITERATIONS; i++) {
            PageResult<OrderSummary> page = dao.searchBySql(criteria);
            if (page.totalElements() != expectedTotal) {
                throw new IllegalStateException("Kết quả thay đổi bất thường ở lần " + i);
            }
        }
        long elapsedMs = System.currentTimeMillis() - start;

        IO.println("Chạy " + ITERATIONS + " lần tìm kiếm (totalElements = " + expectedTotal + "):");
        IO.println("  Tổng thời gian: " + elapsedMs + " ms");
        IO.println("  Trung bình: " + String.format("%.2f", (double) elapsedMs / ITERATIONS) + " ms/lần");
    }
}
