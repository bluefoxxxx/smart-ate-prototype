import com.fazecast.jSerialComm.SerialPort;
import com.fazecast.jSerialComm.SerialPortDataListener;
import com.fazecast.jSerialComm.SerialPortEvent;
import java.io.IOException;

/**
 * 串口管理器：枚举COM口、打开端口、注册数据监听
 */
public class SerialManager {
    private SerialPort activePort;

    /**
     * 列出所有可用串口
     */
    public static void listPorts() {
        SerialPort[] ports = SerialPort.getCommPorts();
        if (ports.length == 0) {
            System.out.println("未检测到可用串口");
            return;
        }
        System.out.println("可用串口:");
        for (int i = 0; i < ports.length; i++) {
            SerialPort p = ports[i];
            System.out.printf("  [%d] %s - %s%n", i, p.getSystemPortName(), p.getDescriptivePortName());
        }
    }

    /**
     * 打开指定端口，配置115200波特率，注册数据监听器
     */
    public SerialPort openPort(String portName, DataProcessor processor, FileStorage storage)
            throws IOException {
        activePort = SerialPort.getCommPort(portName);
        activePort.setBaudRate(115200);
        activePort.setNumDataBits(8);
        activePort.setNumStopBits(1);
        activePort.setParity(SerialPort.NO_PARITY);

        if (!activePort.openPort()) {
            throw new IOException("无法打开串口: " + portName);
        }

        // 注册数据监听器
        activePort.addDataListener(new SerialPortDataListener() {
            @Override
            public int getListeningEvents() {
                return SerialPort.LISTENING_EVENT_DATA_AVAILABLE;
            }

            @Override
            public void serialEvent(SerialPortEvent event) {
                if (event.getEventType() != SerialPort.LISTENING_EVENT_DATA_AVAILABLE) {
                    return;
                }
                byte[] buffer = new byte[activePort.bytesAvailable()];
                int numRead = activePort.readBytes(buffer, buffer.length);

                Double voltage = processor.processBytes(buffer, numRead);
                if (voltage != null) {
                    System.out.printf("[数据] %.2f V%n", voltage);
                    try {
                        storage.writeVoltage(voltage);
                    } catch (IOException e) {
                        System.err.println("[SerialManager] 写入失败: " + e.getMessage());
                    }
                }
            }
        });

        System.out.println("[SerialManager] 串口已打开: " + portName + " @ 115200");
        return activePort;
    }

    public void closePort() {
        if (activePort != null && activePort.isOpen()) {
            activePort.closePort();
            System.out.println("[SerialManager] 串口已关闭");
        }
    }

    public SerialPort getActivePort() {
        return activePort;
    }
}