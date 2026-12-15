package vn.intern.phan3;

import vn.intern.phan2.model.Customer;
import vn.intern.phan2.repository.CustomerRepository;
import vn.intern.phan2.repository.InMemoryCustomerRepository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * MẪU - đọc khách hàng từ file CSV.
 *
 * Chạy: mvn -q compile exec:java -Dexec.mainClass=vn.intern.phan3.CustomerCsvImporter
 *
 * Cách làm:
 *  - Đọc từng dòng, bỏ dòng tiêu đề.
 *  - Dòng nào sai thì ghi vào file lỗi (số dòng + lý do) rồi đọc tiếp, KHÔNG dừng cả chương trình.
 *  - try-with-resources: try (... = ...) { } tự đóng file khi xong, kể cả khi có lỗi.
 *
 * Làm OrderCsvImporter theo đúng cách này.
 */
public class CustomerCsvImporter {

    private final CustomerRepository repository;

    public CustomerCsvImporter(CustomerRepository repository) {
        this.repository = repository;
    }

    /** Trả về số dòng import thành công. */
    public int importFile(Path csvFile, Path errorFile) throws IOException {
        int success = 0;
        int lineNumber = 0;

        try (BufferedReader reader = Files.newBufferedReader(csvFile, StandardCharsets.UTF_8);
             BufferedWriter errorWriter = Files.newBufferedWriter(errorFile, StandardCharsets.UTF_8)) {

            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1 || line.isBlank()) {
                    continue; // bỏ dòng tiêu đề và dòng trống
                }
                try {
                    Customer customer = parseLine(line);
                    repository.save(customer);
                    success++;
                } catch (IllegalArgumentException e) {
                    errorWriter.write("Dòng " + lineNumber + ": " + e.getMessage() + " | " + line);
                    errorWriter.newLine();
                }
            }
        }
        return success;
    }

    private Customer parseLine(String line) {
        // split(",", -1): giữ cả cột rỗng ở cuối, ví dụ "a,b," -> ["a", "b", ""]
        String[] cols = line.split(",", -1);
        if (cols.length != 3) {
            throw new IllegalArgumentException("Cần đúng 3 cột, đang có " + cols.length);
        }
        return new Customer(cols[0], cols[1], cols[2]); // constructor tự kiểm tra mã và tên
    }

    public static void main(String[] args) throws IOException {
        CustomerRepository repository = new InMemoryCustomerRepository();
        CustomerCsvImporter importer = new CustomerCsvImporter(repository);

        int count = importer.importFile(Path.of("data/customers.csv"), Path.of("customers-error.log"));

        IO.println("Import thành công " + count + " khách hàng:");
        repository.findAll().forEach(IO::println);
        IO.println("Các dòng lỗi xem trong file customers-error.log");
    }
}
