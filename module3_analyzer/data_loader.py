"""数据载入模块：读取CSV并预处理，压缩为LLM可消费的文本"""

import pandas as pd
from pathlib import Path


def load_and_preprocess(csv_path: str, max_rows: int = 100) -> str:
    """
    读取CSV日志文件，取最新max_rows条记录，
    计算基本统计量，返回压缩后的文本表示。
    """
    df = pd.read_csv(csv_path, names=["timestamp", "voltage"])
    df = df.dropna()

    recent = df.tail(max_rows).copy()

    stats = {
        "count": len(recent),
        "mean": round(recent["voltage"].mean(), 3),
        "max": round(recent["voltage"].max(), 3),
        "min": round(recent["voltage"].min(), 3),
        "std": round(recent["voltage"].std(), 3),
    }

    # 构建紧凑文本
    lines = [f"总记录数: {stats['count']}"]
    lines.append(f"平均值: {stats['mean']}V")
    lines.append(f"最大值: {stats['max']}V")
    lines.append(f"最小值: {stats['min']}V")
    lines.append(f"标准差: {stats['std']}V")
    lines.append("")
    lines.append("电压数据序列 (V):")
    voltage_list = [f"{v:.2f}" for v in recent["voltage"].tolist()]
    lines.append(", ".join(voltage_list))

    return "\n".join(lines)
