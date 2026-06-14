import java.nio.charset.StandardCharsets;

/**
 * 数据解析器：维护字节缓冲区，按换行符切帧，解析JSON格式电压数据
 */
public class DataProcessor {
    private final StringBuilder buffer = new StringBuilder();

    /**
     * 喂入原始字节数据，解析出完整的电压值。
     * 返回解析到的电压值，如果当前帧不完整则返回 null。
     *
     * 数据格式: {"V": 3.25}\n
     */
    public Double processBytes(byte[] data, int length) {
        String chunk = new String(data, 0, length, StandardCharsets.UTF_8);
        buffer.append(chunk);

        // 查找完整帧（以 \n 结尾）
        int newlineIdx = buffer.indexOf("\n");
        if (newlineIdx == -1) {
            return null; // 帧不完整，继续缓冲
        }

        String frame = buffer.substring(0, newlineIdx).trim();
        buffer.delete(0, newlineIdx + 1); // 移除已处理帧

        if (frame.isEmpty()) {
            return null;
        }

        return parseFrame(frame);
    }

    private Double parseFrame(String frame) {
        // 解析 {"V": 3.25} 格式
        try {
            String key = "\"V\"";
            int vIdx = frame.indexOf(key);
            if (vIdx == -1) return null;

            int colonIdx = frame.indexOf(":", vIdx);
            if (colonIdx == -1) return null;

            int braceIdx = frame.indexOf("}", colonIdx);
            if (braceIdx == -1) braceIdx = frame.length();

            String valueStr = frame.substring(colonIdx + 1, braceIdx).trim();
            return Double.parseDouble(valueStr);
        } catch (NumberFormatException e) {
            System.err.println("[DataProcessor] 解析失败: " + frame);
            return null;
        }
    }
}