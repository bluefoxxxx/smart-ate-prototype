import com.fazecast.jSerialComm.SerialPort;
import java.io.OutputStream;

/**
 * 串口指令下发：向STM8发送启动/停止指令
 */
public class CommandSender {
    public static final byte CMD_START = (byte) 0x01;
    public static final byte CMD_STOP  = (byte) 0x00;

    private final SerialPort port;

    public CommandSender(SerialPort port) {
        this.port = port;
    }

    public void sendStart() {
        sendCommand(CMD_START);
        System.out.println("[CommandSender] 已发送启动指令 (0x01)");
    }

    public void sendStop() {
        sendCommand(CMD_STOP);
        System.out.println("[CommandSender] 已发送停止指令 (0x00)");
    }

    private void sendCommand(byte command) {
        try {
            OutputStream out = port.getOutputStream();
            out.write(command);
            out.flush();
        } catch (Exception e) {
            System.err.println("[CommandSender] 发送失败: " + e.getMessage());
        }
    }
}