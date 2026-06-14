"""报告导出模块：输出Markdown诊断报告"""

from datetime import datetime
from pathlib import Path


def export_report(content: str, output_path: str = None) -> str:
    """
    将LLM分析结果写入Markdown文件。
    返回输出文件的绝对路径。
    """
    if output_path is None:
        output_path = "test_data/Diagnostic_Report.md"

    path = Path(output_path)
    path.parent.mkdir(parents=True, exist_ok=True)

    timestamp = datetime.now().strftime("%Y-%m-%d %H:%M:%S")
    report = f"""# ATE 电压诊断报告

> 生成时间: {timestamp}

---

{content}
"""
    path.write_text(report, encoding="utf-8")
    return str(path.resolve())
