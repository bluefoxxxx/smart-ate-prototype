"""DeepSeek API 客户端（兼容 OpenAI 格式）"""

import os
import json
import requests


DEEPSEEK_BASE_URL = "https://api.deepseek.com"
DEEPSEEK_MODEL = "deepseek-chat"


def call_deepseek(system_prompt: str, user_prompt: str, api_key: str = None) -> str:
    """
    调用 DeepSeek API，返回模型响应文本。
    API Key 优先级：参数 > 环境变量 DEEPSEEK_API_KEY
    """
    if api_key is None:
        api_key = os.environ.get("DEEPSEEK_API_KEY", "")

    if not api_key:
        raise ValueError("请设置 DEEPSEEK_API_KEY 环境变量或传入 api_key 参数")

    headers = {
        "Content-Type": "application/json",
        "Authorization": f"Bearer {api_key}",
    }

    payload = {
        "model": DEEPSEEK_MODEL,
        "messages": [
            {"role": "system", "content": system_prompt},
            {"role": "user", "content": user_prompt},
        ],
        "temperature": 0.3,
        "max_tokens": 2000,
    }

    response = requests.post(
        f"{DEEPSEEK_BASE_URL}/v1/chat/completions",
        headers=headers,
        json=payload,
        timeout=60,
    )
    response.raise_for_status()

    result = response.json()
    return result["choices"][0]["message"]["content"]
