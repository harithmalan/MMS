from flask import Flask, request, jsonify
from flask_cors import CORS
import tensorflow as tf
import numpy as np, json
from PIL import Image
import io

app = Flask(__name__)
CORS(app)

model = tf.keras.models.load_model("mushroom_model.keras")
with open("class_indices.json") as f:
    class_map = json.load(f)

# Thresholds
NOT_MUSHROOM_THRESHOLD   = 0.30   # below 30% -> likely not a mushroom
LOW_CONFIDENCE_THRESHOLD = 0.50   # below 50% -> too uncertain to identify

# Genus-level safety defaults
GENUS_SAFETY = {
    "Agaricus":    "varies",
    "Amanita":     "toxic",
    "Boletus":     "edible",
    "Chanterelle": "edible",
    "Cortinarius": "toxic",
    "Entoloma":    "toxic",
    "Gyromitra":   "toxic",
    "Hygrophorus": "edible",
    "Lactarius":   "varies",
    "Russula":     "varies",
}

MUSHROOM_INFO = {
    "Agaricus":    {"common_name": "Button / Field Mushroom", "description": "One of the most widely cultivated mushrooms. The edible species are safe; toxic ones can cause gastrointestinal issues.", "habitat": "Grasslands, meadows, fields", "season": "Summer-Autumn"},
    "Amanita":     {"common_name": "Amanita", "description": "Contains some of the world's most deadly mushrooms (Death Cap, Destroying Angel). Extreme caution required.", "habitat": "Forests, near oak and pine", "season": "Summer-Autumn"},
    "Boletus":     {"common_name": "Porcini / Bolete", "description": "Many species are prized edibles (porcini). Avoid any with red pores as they may be toxic.", "habitat": "Deciduous and coniferous forests", "season": "Summer-Autumn"},
    "Chanterelle": {"common_name": "Chanterelle", "description": "Highly prized edible with a fruity aroma. Can be confused with false chanterelles.", "habitat": "Forests, under oak, beech, pine", "season": "Summer-Autumn"},
    "Cortinarius": {"common_name": "Webcap", "description": "Large genus; many species contain deadly orellanine toxin that causes kidney failure.", "habitat": "Forests, symbiotic with trees", "season": "Summer-Autumn"},
    "Entoloma":    {"common_name": "Entoloma", "description": "Most species are toxic, causing severe gastrointestinal symptoms.", "habitat": "Grasslands and forests", "season": "Spring-Autumn"},
    "Gyromitra":   {"common_name": "False Morel", "description": "Contains gyromitrin which converts to toxic monomethylhydrazine. Dangerous even when cooked.", "habitat": "Sandy soils, coniferous forests", "season": "Spring"},
    "Hygrophorus": {"common_name": "Waxy Cap", "description": "Most species are edible with a waxy, slimy cap. Some have mild toxicity.", "habitat": "Forests, grasslands", "season": "Autumn-Winter"},
    "Lactarius":   {"common_name": "Milk Cap", "description": "Exudes milky latex when cut. Some are prized edibles (saffron milk cap), others are acrid and toxic.", "habitat": "Forests, symbiotic with trees", "season": "Summer-Autumn"},
    "Russula":     {"common_name": "Brittlegill", "description": "Brittle flesh that crumbles easily. Many edible, some acrid/mildly toxic. Very diverse genus.", "habitat": "Forests", "season": "Summer-Autumn"},
}

IMG_SIZE = (224, 224)

@app.route("/scan", methods=["POST"])
def scan():
    if "image" not in request.files:
        return jsonify({"error": "No image provided"}), 400

    img_bytes = request.files["image"].read()
    img = Image.open(io.BytesIO(img_bytes)).convert("RGB").resize(IMG_SIZE)
    arr = np.expand_dims(np.array(img) / 255.0, axis=0)

    preds = model.predict(arr)[0]
    top_idx = int(np.argmax(preds))
    confidence = float(preds[top_idx])

    # Not a mushroom
    if confidence < NOT_MUSHROOM_THRESHOLD:
        return jsonify({
            "status": "not_mushroom",
            "confidence": round(confidence * 100, 1),
            "message": "This image does not appear to contain a mushroom. Please upload a clear, close-up photo of a mushroom.",
        })

    label = class_map[str(top_idx)]
    parts = label.split("/")
    genus  = parts[0]
    safety = parts[1] if len(parts) > 1 else GENUS_SAFETY.get(genus, "varies")

    info = MUSHROOM_INFO.get(genus, {})

    # Low confidence - mushroom but unrecognized species
    if confidence < LOW_CONFIDENCE_THRESHOLD:
        return jsonify({
            "status": "low_confidence",
            "genus": genus,
            "confidence": round(confidence * 100, 1),
            "common_name": info.get("common_name", genus),
            "safety": safety,
            "message": "This mushroom could not be confidently identified. It may be a species our model has not been trained on.",
            "google_lens_url": "https://lens.google.com/",
        })

    # Recognized
    safety_label = safety if safety in ("edible", "toxic") else "varies"
    if safety_label == "toxic":
        warning = "DANGER: This genus contains highly poisonous species. NEVER consume wild mushrooms based solely on AI. Consult a mycologist."
    elif safety_label == "edible":
        warning = "Even edible species can be confused with toxic lookalikes. Always verify with an expert before consuming."
    else:
        warning = "This genus contains both edible and toxic species. Expert identification is essential before consuming."

    return jsonify({
        "status": "recognized",
        "genus": genus,
        "safety": safety_label,
        "confidence": round(confidence * 100, 1),
        "common_name": info.get("common_name", genus),
        "description": info.get("description", ""),
        "habitat": info.get("habitat", "Unknown"),
        "season": info.get("season", "Unknown"),
        "warning": warning,
    })

if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5001, debug=True)
