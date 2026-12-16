package vn.intern.phan3;

import vn.intern.phan2.model.Order;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;


public class OrderCsvExporter {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public void export(List<Order> orders, Path outputFile) throws IOException {
        if (outputFile.getParent() != null) {
            Files.createDirectories(outputFile.getParent());
        }
        try (BufferedWriter writer = Files.newBufferedWriter(outputFile, StandardCharsets.UTF_8)) {
            writer.write("orderCode,customerCode,status,totalAmount,createdDate");
            writer.newLine();
            for (Order order : orders) {
                writer.write(order.getOrderCode() + ","
                        + order.getCustomerCode() + ","
                        + order.getStatus() + ","
                        + order.getTotalAmount() + ","
                        + order.getCreatedDate().format(DATE_FORMAT));
                writer.newLine();
            }
        }
    }
}
