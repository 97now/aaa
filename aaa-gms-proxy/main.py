from fastapi import FastAPI
from pydantic import BaseModel
from langchain_openai import ChatOpenAI
from dotenv import load_dotenv
import os

load_dotenv()
GMS_KEY = os.getenv("GMS_KEY")
MODEL_NAME = os.getenv("MODEL_NAME", "gpt-4o-mini")

app = FastAPI()

llm = ChatOpenAI(
    model=MODEL_NAME,
    openai_api_base="https://gms.ssafy.io/gmsapi/api.openai.com/v1",
    openai_api_key=GMS_KEY,
    temperature=0,
)

class ScriptRequest(BaseModel):
    prompt: str

@app.post("/generate")
def generate_script(req: ScriptRequest):
    try:
        print("[GMS PROXY] 요청 수신:", req.prompt[:30], "...")
        response = llm.invoke(req.prompt)
        return {"result": response.content}
    except Exception as e:
        print("[GMS PROXY] 오류:", e)
        return {"error": str(e)}
