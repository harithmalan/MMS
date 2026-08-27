FROM python:3.12-slim
WORKDIR /app

COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

COPY api_server.py class_indices.json mushroom_model.keras ./

EXPOSE 5001
# gunicorn, not `python api_server.py` - the latter runs Flask's built-in dev
# server with debug=True, which is a known remote-code-execution risk if it's
# ever reachable from the public internet. gunicorn never imports the
# `if __name__ == "__main__"` block, so this sidesteps that entirely.
CMD ["sh", "-c", "gunicorn -w 2 -b 0.0.0.0:${PORT:-5001} --timeout 120 api_server:app"]
