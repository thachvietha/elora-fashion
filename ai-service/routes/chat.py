from flask import Blueprint, jsonify, request

from models.dto import ChatRequestDTO
from services.gemini_service import generate_chat_response


chat_bp = Blueprint("chat", __name__)


@chat_bp.route("/api/chat", methods=["POST"])
def chat():
    data = request.get_json() or {}
    chat_request = ChatRequestDTO.from_dict(data)

    if not chat_request.message:
        return jsonify({"response": "Tôi có thể giúp gì cho bạn?"}), 200

    reply = generate_chat_response(
        user_message=chat_request.message,
        history=chat_request.history,
    )
    return jsonify({"response": reply}), 200
