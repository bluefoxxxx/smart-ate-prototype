import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 本地CSV存储：将电压数据追加写入 test_log.csv
 */
public class FileStorage {
    private final String filePath;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    private BufferedWriter writer;

    public FileStorage(String filePath) {
        this.filePath = filePath;
    }

    public void open() throws IOException {
        writer = new BufferedWriter(new FileWriter(filePath, true));
        System.out.println("[FileStorage] 日志文件已打开: " + filePath);
    }

    public void writeVoltage(double voltage) throws IOException {
        String timestamp = LocalDateTime.now().format(formatter);
        String line = timestamp + ", " + String.format("%.2f", voltage);
        writer.write(line);
        writer.newLine();
        writer.flush();
    }

    public void close() throws IOException {
        if (writer != null) {
            writer.close();
            System.out.println("[FileStorage] 日志文件已关闭");
        }
    }
}