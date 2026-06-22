# main.py
from fastapi import FastAPI
from pydantic import BaseModel
from typing import List
from transformers import AutoModelForCausalLM, AutoTokenizer, BitsAndBytesConfig
import torch
from fastapi.middleware.cors import CORSMiddleware
from smart_prompt import build_prompt, SEPARATOR
import re

app = FastAPI()

# 允许跨域
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# 模型路径
model_path = "/root/autodl-tmp/model"

# 4-bit 量化配置
bnb_config = BitsAndBytesConfig(
    load_in_4bit=True,
    bnb_4bit_quant_type="nf4",
    bnb_4bit_compute_dtype=torch.float16,
    bnb_4bit_use_double_quant=False
)

# 加载 tokenizer 和模型
tokenizer = AutoTokenizer.from_pretrained(model_path)
model = AutoModelForCausalLM.from_pretrained(
    model_path,
    quantization_config=bnb_config,
    device_map="auto"
)

# Chat 请求模型
class ChatRequest(BaseModel):
    question: str
    history: List[str] = []

# 生成回答并清理提示
def clean_generated_text(text: str) -> str:
    # Step1：清除 prompt 分隔符
    if SEPARATOR in text:
        text = text.split(SEPARATOR)[-1].strip()
    else:
        text = text.strip()

    # Step2：正则去除模型生成中的 LaTeX 符号
    text = re.sub(r"\[ *times *\]", "×", text)               # [ times ] → ×
    text = re.sub(r"\[ *boxed\{([^}]*)\} *\]", r"\1", text)   # [ boxed{内容} ] → 内容
    text = re.sub(r"\{ *([^}]*) *\}", r"\1", text)            # { 元 } → 元
    text = re.sub(r"\[ *([^]]*) *\]", r"\1", text)            # [ 内容 ] → 内容

    # Step3：处理常见运算符
    text = re.sub(r"\[ *div *\]", "÷", text)                  # [ div ] → ÷
    text = re.sub(r"\[ *plus *\]", "+", text)                  # [ plus ] → +
    text = re.sub(r"\[ *minus *\]", "-", text)                 # [ minus ] → -
    text = re.sub(r"\[ *times *\]", "×", text)                 # [ times ] → ×
    
    # Step4：优化乘法、加法、除法等表达式
    text = re.sub(r"(\d+)\s*元\s*×\s*(\d+)\s*个", r"\1元×\2个", text)
    text = re.sub(r"(\d+)\s*米\s*×\s*(\d+)\s*米", r"\1米×\2米", text)  # 面积用的
    text = re.sub(r"(\d+)\s*div\s*(\d+)", r"\1 ÷ \2", text)  # [ 10 div 5 ] → 10 ÷ 5
    text = re.sub(r"(\d+)\s*plus\s*(\d+)", r"\1 + \2", text)  # [ 10 plus 5 ] → 10 + 5
    text = re.sub(r"(\d+)\s*minus\s*(\d+)", r"\1 - \2", text) # [ 10 minus 5 ] → 10 - 5

    # Step5：修复等式
    text = re.sub(r"=\s*(\d+)", r"= \1", text)  # 保证等号后面有空格

    # Step6：整体收尾，清理多余空格
    text = re.sub(r"\s+", " ", text).strip()

    return text


# generate 接口
@app.get("/generate")
async def generate_text(prompt: str, explain_level: str = "normal", max_length: int = 2000):
    full_prompt = build_prompt(prompt, history=[], explain_level=explain_level)
    inputs = tokenizer(full_prompt, return_tensors="pt").to(model.device)
    outputs = model.generate(
        inputs["input_ids"],
        max_length=max_length,
        num_beams=1,
        do_sample=False
    )
    generated_text = tokenizer.decode(outputs[0], skip_special_tokens=True)
    cleaned_text = clean_generated_text(generated_text)

    return {"generated_text": cleaned_text}

# chat 接口（带历史）
@app.post("/chat")
async def chat(request: ChatRequest, explain_level: str = "normal", max_length: int = 4096):
    full_prompt = build_prompt(request.question, history=request.history, explain_level=explain_level)
    inputs = tokenizer(full_prompt, return_tensors="pt").to(model.device)
    outputs = model.generate(
        inputs["input_ids"],
        max_length=max_length,
        num_beams=1,
        do_sample=False
    )
    generated_text = tokenizer.decode(outputs[0], skip_special_tokens=True)
    cleaned_text = clean_generated_text(generated_text)

    return {"response": cleaned_text}
