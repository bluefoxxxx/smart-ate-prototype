"""智能诊断分析 - 主入口

用法:
    python main.py <csv_path> [--api-key KEY]
    python main.py test_data/test_log.csv
"""

import sys
from data_loader import load_and_preprocess
from prompt_builder import build_user_prompt, SYSTEM_PROMPT
from llm_client import call_deepseek
from report_exporter import export_report


def main():
    if len(sys.argv) < 2:
        print("用法: python main.py <csv_path> [--api-key KEY]")
        print("示例: python main.py test_data/test_log.csv")
        sys.exit(1)

    csv_path = sys.argv[1]
    api_key = None

    # 解析可选 --api-key 参数
    args = sys.argv[2:]
    for i, arg in enumerate(args):
        if arg == "--api-key" and i + 1 < len(args):
            api_key = args[i + 1]

    print(f"[1/4] 读取数据: {csv_path}")
    data_text = load_and_preprocess(csv_path)

    print(f"[2/4] 构建Prompt...")
    user_prompt = build_user_prompt(data_text)

    print(f"[3/4] 调用DeepSeek API分析...")
    result = call_deepseek(
        system_prompt=SYSTEM_PROMPT,
        user_prompt=user_prompt,
        api_key=api_key,
    )

    print(f"[4/4] 生成报告...")
    report_path = export_report(result)
    print(f"\n诊断完成! 报告已保存至: {report_path}")
    print("\n" + "=" * 50)
    print(result)
    print("=" * 50)


if __name__ == "__main__":
    main()
