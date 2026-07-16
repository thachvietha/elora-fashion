import threading
import time
from datetime import datetime, timedelta

from services.admin_service import PROACTIVE_ADMIN_INTERVAL_MINUTES
from services.gemini_service import generate_admin_proactive_digest


_subscriptions = {}
_lock = threading.Lock()
_worker_started = False
_message_counter = 0


def _utcnow():
    return datetime.now().astimezone()


def _next_message_id():
    global _message_counter
    _message_counter += 1
    return _message_counter


def _build_message(session_key, payload):
    generated_at = payload.get("meta", {}).get("generatedAt", _utcnow().isoformat())
    return {
        "id": _next_message_id(),
        "sessionKey": session_key,
        "generatedAt": generated_at,
        "response": payload.get("response", ""),
        "intent": payload.get("intent", "ADMIN_PROACTIVE_DIGEST"),
        "meta": payload.get("meta", {}),
    }


def _generate_message(session_key, subscription):
    payload = generate_admin_proactive_digest(
        admin_context=subscription.get("admin_context", ""),
        admin_data=subscription.get("admin_data", {}),
    )
    message = _build_message(session_key, payload)
    subscription["messages"].append(message)
    subscription["last_generated_at"] = message["generatedAt"]
    subscription["next_run_at"] = (
        _utcnow() + timedelta(minutes=subscription["interval_minutes"])
    ).isoformat()


def _worker_loop():
    while True:
        now = _utcnow()
        with _lock:
            for session_key, subscription in _subscriptions.items():
                if not subscription.get("enabled", True):
                    continue
                next_run_at = datetime.fromisoformat(subscription["next_run_at"])
                if now >= next_run_at:
                    _generate_message(session_key, subscription)
        time.sleep(1)


def ensure_worker_started():
    global _worker_started
    with _lock:
        if _worker_started:
            return
        worker = threading.Thread(target=_worker_loop, name="admin-proactive-worker", daemon=True)
        worker.start()
        _worker_started = True


def upsert_subscription(
    session_key,
    *,
    admin_context="",
    admin_data=None,
    interval_minutes=None,
    enabled=True,
    generate_now=True,
):
    effective_interval = max(1, int(interval_minutes or PROACTIVE_ADMIN_INTERVAL_MINUTES))
    now = _utcnow()

    with _lock:
        existing_messages = _subscriptions.get(session_key, {}).get("messages", [])
        subscription = {
            "session_key": session_key,
            "admin_context": admin_context or "",
            "admin_data": admin_data if isinstance(admin_data, dict) else {},
            "interval_minutes": effective_interval,
            "enabled": enabled,
            "messages": existing_messages,
            "created_at": _subscriptions.get(session_key, {}).get("created_at", now.isoformat()),
            "last_generated_at": _subscriptions.get(session_key, {}).get("last_generated_at"),
            "next_run_at": (now + timedelta(minutes=effective_interval)).isoformat(),
        }
        _subscriptions[session_key] = subscription
        if enabled and generate_now:
            _generate_message(session_key, subscription)

        return {
            "sessionKey": session_key,
            "enabled": subscription["enabled"],
            "intervalMinutes": subscription["interval_minutes"],
            "createdAt": subscription["created_at"],
            "lastGeneratedAt": subscription["last_generated_at"],
            "nextRunAt": subscription["next_run_at"],
            "messageCount": len(subscription["messages"]),
        }


def get_messages(session_key, after_id=0):
    with _lock:
        subscription = _subscriptions.get(session_key)
        if not subscription:
            return None
        messages = [item for item in subscription["messages"] if item["id"] > after_id]
        return {
            "sessionKey": session_key,
            "enabled": subscription["enabled"],
            "intervalMinutes": subscription["interval_minutes"],
            "lastGeneratedAt": subscription["last_generated_at"],
            "nextRunAt": subscription["next_run_at"],
            "messages": messages,
        }


def stop_subscription(session_key):
    with _lock:
        subscription = _subscriptions.get(session_key)
        if not subscription:
            return None
        subscription["enabled"] = False
        return {
            "sessionKey": session_key,
            "enabled": False,
            "intervalMinutes": subscription["interval_minutes"],
            "lastGeneratedAt": subscription["last_generated_at"],
            "nextRunAt": subscription["next_run_at"],
        }
