"""Local prediction server. Java sends text here, gets back AI/Human."""
import os
import joblib
from flask import Flask, request, jsonify

app = Flask(__name__)
MODEL_PATH = os.path.join(os.path.dirname(__file__), "model", "ai_human_model.joblib")
model = joblib.load(MODEL_PATH)          # loaded once at startup
print("Model loaded:", MODEL_PATH)

@app.get("/health")
def health():
    return jsonify(status="ok")

@app.post("/predict")
def predict():
    data = request.get_json(force=True, silent=True) or {}
    text = (data.get("text") or "").strip()
    if not text:
        return jsonify(error="Text is empty"), 400
    prob_ai = float(model.predict_proba([text])[0][1])   # 1 = AI, 0 = human (same as notebook)
    return jsonify(label="AI" if prob_ai >= 0.5 else "Human", prob_ai=prob_ai)

if __name__ == "__main__":
    app.run(host="127.0.0.1", port=5000)
