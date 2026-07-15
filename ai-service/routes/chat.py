from flask import Blueprint, jsonify, request

from models.dto import ChatRequestDTO
from services.admin_proactive_service import get_messages, stop_subscription, upsert_subscription
from services.gemini_service import generate_admin_proactive_digest, generate_chat_response


chat_bp = Blueprint("chat", __name__)


@chat_bp.route("/api/chat", methods=["POST"])
def chat():
    data = request.get_json() or {}
    chat_request = ChatRequestDTO.from_dict(data)

    if not chat_request.message and not chat_request.action:
        return jsonify({"response": "Tôi có thể giúp gì cho bạn?"}), 200

    reply_payload = generate_chat_response(
        user_message=chat_request.message,
        history=chat_request.history,
        action=chat_request.action,
        chat_status=chat_request.chat_status,
        is_admin=chat_request.is_admin,
        admin_context=chat_request.admin_context,
        admin_data=chat_request.admin_data,
    )
    return jsonify(reply_payload), 200


@chat_bp.route("/api/chat/admin/proactive-summary", methods=["POST"])
def proactive_admin_summary():
    data = request.get_json() or {}
    chat_request = ChatRequestDTO.from_dict(data)
    reply_payload = generate_admin_proactive_digest(
        admin_context=chat_request.admin_context,
        admin_data=chat_request.admin_data,
    )
    return jsonify(reply_payload), 200


@chat_bp.route("/api/chat/admin/proactive-subscriptions", methods=["POST"])
def create_proactive_admin_subscription():
    data = request.get_json() or {}
    chat_request = ChatRequestDTO.from_dict(data)
    session_key = (data.get("sessionKey") or "default-admin-session").strip()
    interval_minutes = data.get("intervalMinutes")
    subscription = upsert_subscription(
        session_key,
        admin_context=chat_request.admin_context,
        admin_data=chat_request.admin_data,
        interval_minutes=interval_minutes,
        enabled=data.get("enabled", True) is not False,
        generate_now=data.get("generateNow", True) is not False,
    )
    return jsonify(subscription), 200


@chat_bp.route("/api/chat/admin/proactive-subscriptions/<session_key>/messages", methods=["GET"])
def get_proactive_admin_messages(session_key):
    after_id = int(request.args.get("afterId", "0") or 0)
    payload = get_messages(session_key, after_id=after_id)
    if payload is None:
        return jsonify({"message": "Không tìm thấy subscription."}), 404
    return jsonify(payload), 200


@chat_bp.route("/api/chat/admin/proactive-subscriptions/<session_key>", methods=["DELETE"])
def delete_proactive_admin_subscription(session_key):
    payload = stop_subscription(session_key)
    if payload is None:
        return jsonify({"message": "Không tìm thấy subscription."}), 404
    return jsonify(payload), 200
