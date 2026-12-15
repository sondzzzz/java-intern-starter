package vn.intern.phan5;

/**
 * TODO - sinh dữ liệu lớn bằng batch.
 *
 * Yêu cầu:
 *  - Sinh 1.000 khách hàng, 100.000 đơn hàng có ngày tạo rải đều trong 12 tháng gần nhất,
 *    mỗi đơn 1-5 dòng item (khoảng 300.000 dòng).
 *  - TOTAL_AMOUNT của đơn phải bằng tổng AMOUNT của các item.
 *  - Cố ý tạo khoảng 1% đơn có CUSTOMER_ID không tồn tại (dữ liệu "mồ côi" của FK mềm).
 *
 * Làm 3 cách và ghi lại thời gian chạy (System.currentTimeMillis() trước và sau):
 *  1. Insert từng dòng, auto-commit bật              (thử với 1.000 đơn thôi, rất chậm)
 *  2. Insert từng dòng, commit 1 lần cuối
 *  3. ps.addBatch() mỗi dòng, cứ 1.000 dòng gọi ps.executeBatch() một lần, commit cuối
 *
 * Gợi ý: Random random = new Random(); random.nextInt(1, 6) cho số từ 1 đến 5.
 */
public class BatchInsertDemo {

    public static void main(String[] args) {
        // TODO
        IO.println("TODO");
    }
}
