package vn.intern.phan3;

import vn.intern.phan2.service.OrderService;

import java.io.IOException;
import java.nio.file.Path;

/**
 * TODO - đọc đơn hàng từ data/orders.csv, làm theo mẫu {@link CustomerCsvImporter}.
 *
 * Định dạng mỗi dòng (một đơn có nhiều sản phẩm thì có nhiều dòng cùng orderCode):
 *   orderCode,customerCode,productCode,productName,quantity,unitPrice,createdDate
 *   createdDate có dạng yyyy-MM-dd HH:mm:ss
 *
 * Yêu cầu:
 *  - Gom các dòng cùng orderCode thành một đơn (gợi ý: Map<String, List<String[]>>).
 *  - Dòng sai (thiếu cột, số lượng không phải số hoặc <= 0, giá không phải số,
 *    ngày sai định dạng, khách hàng không tồn tại...) ghi vào file lỗi kèm số dòng và lý do.
 *  - Một đơn có bất kỳ dòng nào sai thì bỏ cả đơn đó, các đơn khác vẫn import.
 *  - Trả về số đơn import thành công.
 *
 * File data/orders.csv đã cố ý có sẵn vài dòng sai để kiểm tra.
 * Gợi ý đọc ngày: LocalDateTime.parse(text, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
 */
public class OrderCsvImporter {

    private final OrderService orderService;

    public OrderCsvImporter(OrderService orderService) {
        this.orderService = orderService;
    }

    public int importFile(Path csvFile, Path errorFile) throws IOException {
        throw new UnsupportedOperationException("TODO");
    }
}
