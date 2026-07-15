import os

from dotenv import load_dotenv
from flask import Flask
from flask_cors import CORS


load_dotenv()

from routes.chat import chat_bp
from routes.product import product_bp
from services.admin_proactive_service import ensure_worker_started


def create_app():
    app = Flask(__name__)
    CORS(app)

    app.register_blueprint(chat_bp)
    app.register_blueprint(product_bp)
    ensure_worker_started()
    return app


app = create_app()


if __name__ == "__main__":
    port = int(os.environ.get("PORT", 5005))
    app.run(host="0.0.0.0", port=port, debug=True)
