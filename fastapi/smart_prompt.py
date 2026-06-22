# smart_prompt.py
from typing import List

# 分隔符
SEPARATOR = "\n\n【开始解题】\n"

# few-shot examples
few_shot_examples = {
    "simple": {
        "math": """
题目：一个底6cm高10cm的三角形面积是多少？
答案：
- 知识点：三角形面积 = 1/2 × 底 × 高
- 步骤：1/2 × 6 × 10 = 30
- 易错点：忘记乘以1/2
- 最终答案：30
""",
        "probability": """
题目：掷一枚公平硬币，出现正面的概率是多少？
答案：
- 知识点：硬币有两种等可能结果
- 步骤：成功结果数/总结果数 = 1/2
- 易错点：以为是1/3
- 最终答案：1/2
""",
        "geometry": """
题目：一个边长为5cm的正方形面积是多少？
答案：
- 知识点：正方形面积 = 边长 × 边长
- 步骤：5 × 5 = 25
- 易错点：计算错误
- 最终答案：25
"""
    },
    "normal": {
        "math": "",
        "probability": "",
        "geometry": ""
    },
    "detailed": {
        "math": """
题目：一个底为8cm高为12cm的三角形面积是多少？
答案：
- 知识点：三角形面积 = 1/2 × 底 × 高
- 步骤推导：
  1. 先取底边长度8cm
  2. 再取高12cm
  3. 计算：1/2 × 8 × 12 = 48
- 易错点：忽略1/2或单位计算错误
- 最终答案：48
"""
    }
}

# 判断题目类型
def detect_question_type(question: str) -> str:
    if "概率" in question or "可能性" in question:
        return "probability"
    elif "面积" in question or "几何" in question or "边长" in question:
        return "geometry"
    else:
        return "math"

# 构建 prompt
def build_prompt(question: str, history: List[str] = None, explain_level: str = "normal") -> str:
    q_type = detect_question_type(question)

    # Few-shot 示例
    few_shot = few_shot_examples.get(explain_level, {}).get(q_type, "")

    # 历史对话拼接
    history_prompt = ""
    if history:
        for idx, past in enumerate(history):
            history_prompt += f"【历史问题{idx+1}】：{past}\n"

    # 组织完整 prompt
    full_prompt = ""
    if few_shot:
        full_prompt += few_shot + "\n\n"

    full_prompt += f"""
你是一位数学AI导师。你的任务是帮学生解决数学问题。

{history_prompt}
【当前问题】：{question}

请按照以下步骤回答：
1. 知识点提取
2. 步骤推导
3. 易错点提醒
4. 最终答案： ”

{SEPARATOR}
"""
    return full_prompt
