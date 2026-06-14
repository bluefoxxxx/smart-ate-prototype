"""生成模拟电压测试数据，用于无硬件环境下验证模块3"""

import csv
import random
from datetime import datetime, timedelta
from pathlib import Path


def generate_mock_csv(output_path: str = "test_data/test_log.csv", rows: int = 100):
    """生成模拟电压日志：基础3.3V + 微小噪声 + 偶发异常"""
    Path(output_path).parent.mkdir(parents=True, exist_ok=True)

    base_time = datetime.now()
    with open(output_path, "w", newline="", encoding="utf-8") as f:
        writer = csv.writer(f)
        for i in range(rows):
            t = base_time + timedelta(seconds=i * 0.1)

            # 95%概率正常，5%概率异常
            if random.random() < 0.95:
                voltage = 3.30 + random.uniform(-0.05, 0.05)  # 正常波动
            else:
                # 异常模式：跌落或毛刺
                anomaly_type = random.choice(["dip", "spike"])
                if anomaly_type == "dip":
                    voltage = random.uniform(2.50, 3.00)  # 电压跌落
                else:
                    voltage = random.uniform(3.60, 4.00)  # 电压毛刺

            writer.writerow([t.strftime("%Y-%m-%d %H:%M:%S.%f")[:-3], round(voltage, 2)])

    print(f"已生成 {rows} 条模拟数据 -> {output_path}")


if __name__ == "__main__":
    generate_mock_csv()
