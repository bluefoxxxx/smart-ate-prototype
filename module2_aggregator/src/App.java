import java.io.IOException;
import java.util.Random;
import java.util.Scanner;

/**
 * 上位机主程序入口
 *
 * 用法:
 *   java App                    -- 正常串口模式（需硬件连接）
 *   java App --mock             -- Mock模式（自动生成模拟数据）
 *   java App --list             -- 列出可用串口
 */
public class App {
    private static final String CSV_PATH = "test_data/test_log.csv";
    private static volatile boolean running = false;

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("  Smart ATE - 上位机数据调度模块 v1.0");
        System.out.println("========================================");

        // --list 模式
        if (args.length > 0 && args[0].equals("--list")) {
            SerialManager.listPorts();
            return;
        }

        // --mock 模式
        if (args.length > 0 && args[0].equals("--mock")) {
            runMockMode();
            return;
        }

        // 正常串口模式
        runSerialMode();
    }

    /**
     * Mock模式：自动生成模拟电压数据，无需硬件连接
     */
    private static void runMockMode() {
        System.out.println("[模式] Mock模拟数据模式");
        System.out.println("输入 'start' 开始生成, 'stop' 停止, 'exit' 退出\n");

        FileStorage storage = new FileStorage(CSV_PATH);
        try {
            storage.open();
        } catch (IOException e) {
            System.err.println("无法打开日志文件: " + e.getMessage());
            return;
        }

        Scanner scanner = new Scanner(System.in);
        Thread mockThread = null;

        while (true) {
            System.out.print("> ");
            String cmd = scanner.nextLine().trim().toLowerCase();

            switch (cmd) {
                case "start":
                    if (running) {
                        System.out.println("[提示] 已经在运行中");
                        break;
                    }
                    running = true;
                    mockThread = new Thread(() -> generateMockData(storage));
                    mockThread.setDaemon(true);
                    mockThread.start();
                    break;

                case "stop":
                    running = false;
                    System.out.println("[提示] 已停止数据生成");
                    break;

                case "exit":
                    running = false;
                    try {
                        storage.close();
                    } catch (IOException e) {
                        // ignore
                    }
                    System.out.println("程序退出");
                    scanner.close();
                    return;

                default:
                    System.out.println("未知命令。可用: start, stop, exit");
            }
        }
    }

    private static void generateMockData(FileStorage storage) {
        Random rand = new Random();
        System.out.println("[Mock] 开始生成模拟数据...");
        int count = 0;

        while (running) {
            double voltage;
            if (rand.nextDouble() < 0.95) {
                voltage = 3.30 + rand.nextDouble() * 0.10 - 0.05; // 3.25 ~ 3.35
            } else {
                // 5%概率异常
                if (rand.nextBoolean()) {
                    voltage = 2.50 + rand.nextDouble() * 0.50; // 2.50 ~ 3.00 跌落
                } else {
                    voltage = 3.60 + rand.nextDouble() * 0.40; // 3.60 ~ 4.00 毛刺
                }
            }

            voltage = Math.round(voltage * 100.0) / 100.0; // 保留2位小数
            System.out.printf("[Mock] %.2f V (第%d条)%n", voltage, ++count);

            try {
                storage.writeVoltage(voltage);
            } catch (IOException e) {
                System.err.println("[Mock] 写入失败: " + e.getMessage());
            }

            try {
                Thread.sleep(100); // 100ms 采样间隔，模拟 10Hz 采样率
            } catch (InterruptedException e) {
                break;
            }
        }
        System.out.println("[Mock] 数据生成已停止，共生成 " + count + " 条记录");
    }

    /**
     * 正常串口模式（需硬件连接）
     */
    private static void runSerialMode() {
        SerialManager.listPorts();

        Scanner scanner = new Scanner(System.in);
        System.out.print("\n请输入串口名 (如 COM3): ");
        String portName = scanner.nextLine().trim();

        DataProcessor processor = new DataProcessor();
        FileStorage storage = new FileStorage(CSV_PATH);

        SerialManager manager = new SerialManager();
        try {
            storage.open();
            manager.openPort(portName, processor, storage);

            CommandSender sender = new CommandSender(manager.getActivePort());

            System.out.println("\n命令: start - 启动测试 | stop - 停止测试 | exit - 退出\n");

            while (true) {
                System.out.print("> ");
                String cmd = scanner.nextLine().trim().toLowerCase();

                switch (cmd) {
                    case "start":
                        sender.sendStart();
                        break;
                    case "stop":
                        sender.sendStop();
                        break;
                    case "exit":
                        manager.closePort();
                        storage.close();
                        System.out.println("程序退出");
                        scanner.close();
                        return;
                    default:
                        System.out.println("未知命令。可用: start, stop, exit");
                }
            }
        } catch (IOException e) {
            System.err.println("串口错误: " + e.getMessage());
        }
    }
}