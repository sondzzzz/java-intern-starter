package vn.intern.phan3;

import vn.intern.phan2.model.Customer;
import vn.intern.phan2.model.Order;
import vn.intern.phan2.model.OrderItem;
import vn.intern.phan2.repository.CustomerRepository;
import vn.intern.phan2.repository.InMemoryCustomerRepository;
import vn.intern.phan2.repository.InMemoryOrderRepository;
import vn.intern.phan2.repository.OrderRepository;
import vn.intern.phan2.service.OrderService;
import vn.intern.phan3.exception.InvalidOrderException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final OrderService orderService;

    public OrderCsvImporter(OrderService orderService) {
        this.orderService = orderService;
    }

    public int importFile(Path csvFile, Path errorFile) throws IOException {
        int success = 0;
        int lineNumber = 0;

        Map<String, List<String>> orderLines = new LinkedHashMap<>();
        Map<String, List<Integer>> orderLineNumbers = new LinkedHashMap<>();

        try (BufferedReader reader = Files.newBufferedReader(csvFile, StandardCharsets.UTF_8);
             BufferedWriter errorWriter = Files.newBufferedWriter(errorFile, StandardCharsets.UTF_8)) {

            // Bước 1: đọc từng dòng và gom các dòng cùng orderCode
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1 || line.isBlank()) {
                    continue; // bỏ dòng tiêu đề và dòng trống
                }
                String orderCode = line.split(",", -1)[0].trim().toUpperCase();
                if (orderCode.isEmpty()) {
                    writeError(errorWriter, lineNumber, "Mã đơn hàng không được để trống", line);
                    continue;
                }
                if (!orderLines.containsKey(orderCode)) {
                    orderLines.put(orderCode, new ArrayList<>());
                    orderLineNumbers.put(orderCode, new ArrayList<>());
                }
                orderLines.get(orderCode).add(line);
                orderLineNumbers.get(orderCode).add(lineNumber);
            }

            // Bước 2: kiểm tra từng đơn đã gom và tạo đơn hợp lệ
            for (String orderCode : orderLines.keySet()) {
                List<String> lines = orderLines.get(orderCode);
                List<Integer> lineNumbers = orderLineNumbers.get(orderCode);

                String customerCode = null;
                LocalDateTime createdDate = null;
                List<OrderItem> items = new ArrayList<>();
                boolean hasError = false;

                for (int i = 0; i < lines.size(); i++) {
                    String currentLine = lines.get(i);
                    int currentLineNumber = lineNumbers.get(i);
                    try {
                        String[] cols = currentLine.split(",", -1);
                        if (cols.length != 7) {
                            throw new IllegalArgumentException("Cần đúng 7 cột, đang có " + cols.length);
                        }
                        customerCode = cols[1].trim().toUpperCase();
                        createdDate = LocalDateTime.parse(cols[6].trim(), DATE_FORMAT);
                        items.add(parseItem(cols));
                    } catch (IllegalArgumentException | DateTimeParseException e) {
                        writeError(errorWriter, currentLineNumber, e.getMessage(), currentLine);
                        hasError = true;
                    }
                }

                if (hasError) {
                    continue;
                }

                try {
                    orderService.createOrder(orderCode, customerCode, items, createdDate);
                    success++;
                } catch (InvalidOrderException e) {
                    writeError(errorWriter, lineNumbers.get(0), e.getMessage(), lines.get(0));
                }
            }
        }
        return success;
    }

    private OrderItem parseItem(String[] cols) {
        int quantity = Integer.parseInt(cols[4].trim());
        BigDecimal unitPrice = new BigDecimal(cols[5].trim());
        return new OrderItem(cols[2], cols[3], quantity, unitPrice);
    }

    private void writeError(BufferedWriter writer, int lineNumber, String reason, String line) throws IOException {
        writer.write("Dòng " + lineNumber + ": " + reason + " | " + line);
        writer.newLine();
    }

    public static void main(String[] args) throws IOException {
        CustomerRepository customerRepository = new InMemoryCustomerRepository();
        customerRepository.save(new Customer("KH001", "Nguyễn Văn An", "0901234567"));
        customerRepository.save(new Customer("KH002", "Trần Thị Bình", "0912345678"));
        customerRepository.save(new Customer("KH003", "Lê Văn Cường", "0987654321"));

        OrderRepository orderRepository = new InMemoryOrderRepository();
        OrderService orderService = new OrderService(orderRepository, customerRepository);
        OrderCsvImporter importer = new OrderCsvImporter(orderService);

        int count = importer.importFile(Path.of("data/orders.csv"), Path.of("orders-error.log"));

        IO.println("Import thành công " + count + " đơn hàng:");
        for (Order o : orderRepository.findAll()) {
            IO.println(o);
        }
        IO.println("Các dòng lỗi xem trong file orders-error.log");
    }
}
