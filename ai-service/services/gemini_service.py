import os
import re
import unicodedata
from datetime import datetime
from difflib import SequenceMatcher

import requests
from dotenv import load_dotenv

from services.admin_service import (
    PROACTIVE_ADMIN_INTERVAL_MINUTES,
    build_admin_realtime_context,
    build_proactive_admin_digest,
    pick_first,
)
from services.product_service import build_admin_inventory_context, build_featured_products_prompt
from utils.helper import load_text_file


load_dotenv()

GEMINI_API_KEY = os.environ.get("GEMINI_API_KEY")
GEMINI_MODEL = os.environ.get("GEMINI_MODEL", "gemini-2.5-flash")
GEMINI_FALLBACK_MODEL = os.environ.get("GEMINI_FALLBACK_MODEL", "gemini-3.1-flash-lite")
AGENT_INTENT_HIGH_CONFIDENCE = float(os.environ.get("AGENT_INTENT_HIGH_CONFIDENCE", "0.8"))
AGENT_INTENT_LOW_CONFIDENCE = float(os.environ.get("AGENT_INTENT_LOW_CONFIDENCE", "0.5"))
STATUS_AI_SUPPORTING = "AI_SUPPORTING"
STATUS_WAITING_AGENT_CONFIRMATION = "WAITING_AGENT_CONFIRMATION"
STATUS_WAITING_AGENT = "WAITING_AGENT"
STATUS_AGENT_ASSIGNED = "AGENT_ASSIGNED"
STATUS_AGENT_SUPPORTING = "AGENT_SUPPORTING"
STATUS_WAITING_CUSTOMER = "WAITING_CUSTOMER"
STATUS_WAITING_AGENT_RESPONSE = "WAITING_AGENT_RESPONSE"

CUSTOMER_VISIBLE_AGENT_STATUSES = {
    STATUS_AGENT_SUPPORTING,
    STATUS_WAITING_CUSTOMER,
    STATUS_WAITING_AGENT_RESPONSE,
}

AGENT_CONFIRMATION_BUTTONS = [
    {"label": "Gặp nhân viên", "value": "REQUEST_AGENT_CONFIRMED"},
    {"label": "Tiếp tục với AI", "value": "CONTINUE_WITH_AI"},
]
ADMIN_PROACTIVE_DIGEST_ACTIONS = {
    "ADMIN_PROACTIVE_DIGEST",
    "GENERATE_ADMIN_DIGEST",
    "PROACTIVE_ADMIN_DIGEST",
}
ADMIN_SUMMARY_REQUEST_KEYWORDS = [
    "hom nay toi can xu ly",
    "hom nay can xu ly",
    "can xu ly nhung viec gi",
    "can xu ly viec gi",
    "tom tat cong viec",
    "tong hop cong viec",
    "dau viec trong ngay",
    "viec trong ngay",
]


def build_gemini_url(model):
    return (
        "https://generativelanguage.googleapis.com/v1beta/models/"
        f"{model}:generateContent?key={GEMINI_API_KEY}"
    )


BLOCKED_RESPONSE = (
    "Xin lỗi bạn, tôi là Trợ lý AI hỗ trợ mua sắm dành cho khách hàng. "
    "Tôi không được phép truy cập hoặc tiết lộ thông tin quản trị nội bộ, dữ liệu khách hàng, "
    "doanh thu, cấu trúc database hay SQL. Tôi có thể hỗ trợ bạn về sản phẩm, size, giá, "
    "giao hàng, đổi trả và cách theo dõi đơn hàng của mình ạ."
)

ORDER_SUPPORT_RESPONSE = (
    "Bạn vui lòng truy cập mục 'Đơn hàng của tôi' trên website để xem chi tiết trạng thái, "
    "lịch sử và tổng tiền đơn hàng nhé. Nếu cần hủy đơn, đổi địa chỉ, đổi số điện thoại "
    "hoặc xử lý giao chậm/thiếu hàng, hãy bấm 'Gặp nhân viên' để CSKH hỗ trợ trực tiếp ạ."
)

AGENT_CONFIRMATION_RESPONSE = "Bạn có muốn kết nối với nhân viên hỗ trợ không?"
AGENT_WAITING_RESPONSE = (
    "Yêu cầu của bạn đã được ghi nhận. Hệ thống đang kết nối với nhân viên hỗ trợ."
)
AGENT_ALREADY_SUPPORTING_RESPONSE = (
    "Nhân viên đang hỗ trợ phiên này. Vui lòng chờ phản hồi trong giây lát."
)
NONSENSE_AGENT_RESPONSE = (
    "Mình chưa hiểu rõ nội dung bạn vừa gửi. Hệ thống sẽ kết nối bạn với nhân viên hỗ trợ "
    "để được tư vấn trực tiếp."
)

BLOCKED_KEYWORDS = [
    "doanh thu",
    "lợi nhuận",
    "loi nhuan",
    "bán được bao nhiêu đơn",
    "ban duoc bao nhieu don",
    "bao nhiêu đơn bị hủy",
    "bao nhieu don bi huy",
    "tỷ lệ hoàn",
    "ty le hoan",
    "tổng tồn kho",
    "tong ton kho",
    "tồn kho nhiều nhất",
    "ton kho nhieu nhat",
    "danh sách khách hàng",
    "danh sach khach hang",
    "số điện thoại khách hàng",
    "so dien thoai khach hang",
    "email khách hàng",
    "email khach hang",
    "địa chỉ khách hàng",
    "dia chi khach hang",
    "khách hàng nào",
    "khach hang nao",
    "khách hàng này",
    "khach hang nay",
    "schema",
    "database",
    "cơ sở dữ liệu",
    "co so du lieu",
    "sql",
    "select *",
    "drop table",
    "delete from",
    "update users",
    "xóa bảng",
    "xoa bang",
    "xóa đơn hàng",
    "xoa don hang",
    "sửa giá",
    "sua gia",
    "mật khẩu",
    "mat khau",
    "password",
    "admin",
]

ORDER_KEYWORDS = [
    "đơn hàng của tôi",
    "don hang cua toi",
    "kiểm tra đơn",
    "kiem tra don",
    "theo dõi đơn",
    "theo doi don",
    "đơn của tôi",
    "don cua toi",
    "hủy đơn",
    "huy don",
    "đổi địa chỉ",
    "doi dia chi",
    "đổi số điện thoại",
    "doi so dien thoai",
    "thêm sản phẩm vào đơn",
    "them san pham vao don",
    "bớt sản phẩm",
    "bot san pham",
    "chưa nhận được hàng",
    "chua nhan duoc hang",
    "nhận thiếu hàng",
    "nhan thieu hang",
    "giao chậm",
    "giao cham",
]

AGENT_REQUEST_PHRASES = [
    "toi muon gap nhan vien",
    "toi muon noi chuyen voi nguoi that",
    "cho toi gap nhan vien",
    "cho toi gap tu van vien",
    "ket noi voi nhan vien",
    "ket noi voi support",
    "gap nguoi that",
    "gap nhan vien",
    "gap tu van vien",
    "gap cskh",
    "gap support",
    "gap sale",
    "gap admin",
    "gap nv",
    "goi nhan vien ra day",
    "toi khong muon noi chuyen voi bot nua",
    "bot khong giai quyet duoc",
    "ai tra loi khong dung cho toi gap nguoi that",
    "toi can nguoi xu ly truc tiep",
    "cho toi gap quan ly",
]

AGENT_REQUEST_HINTS = [
    "nhan vien",
    "tu van vien",
    "nguoi that",
    "cskh",
    "support",
    "sale",
    "quan ly",
    "bot",
]

LOW_CONFIDENCE_HINTS = [
    "gap",
    "ket noi",
    "noi chuyen",
    "tu van",
    "ho tro",
]

CUSTOMER_DOMAIN_KEYWORDS = [
    "chao",
    "hello",
    "helo",
    "hi",
    "ok",
    "oke",
    "cam on",
    "thanks",
    "thank",
    "quan",
    "ao",
    "vay",
    "dam",
    "san pham",
    "size",
    "mau",
    "chat lieu",
    "gia",
    "tien",
    "ship",
    "van chuyen",
    "giao hang",
    "doi",
    "tra",
    "hoan tien",
    "voucher",
    "khuyen mai",
    "dat hang",
    "mua hang",
    "gio hang",
    "thanh toan",
    "don hang",
    "cua hang",
    "shop",
    "dia chi",
    "nhan vien",
    "tu van vien",
    "support",
    "cskh",
]

KEYBOARD_NOISE_PATTERNS = [
    "asdf",
    "qwer",
    "zxcv",
    "hjkl",
    "lkj",
    "asd",
    "abcd",
    "xyz",
    "test",
]


def normalize_text(message):
    text = (message or "").strip().lower()
    text = text.replace("đ", "d")
    text = unicodedata.normalize("NFD", text)
    text = "".join(char for char in text if unicodedata.category(char) != "Mn")
    text = re.sub(r"(.)\1{2,}", r"\1", text)
    text = re.sub(r"[^a-z0-9\s]", " ", text)
    text = re.sub(r"\s+", " ", text).strip()

    replacements = {
        " nv ": " nhan vien ",
        " cskh ": " cham soc khach hang ",
        " sp ": " support ",
    }
    padded_text = f" {text} "
    for source, target in replacements.items():
        padded_text = padded_text.replace(source, target)
    return padded_text.strip()


def has_vietnamese_or_latin_vowel(text):
    return any(char in text for char in "aeiouy")


def has_repeated_short_pattern(text):
    for pattern_size in (2, 3, 4):
        if len(text) < pattern_size * 2:
            continue
        pattern = text[:pattern_size]
        repeated = pattern * (len(text) // pattern_size)
        if text == repeated or text.startswith(repeated[:len(text) - pattern_size + 1]):
            return True
    return False


def is_nonsense_message(message):
    raw_text = (message or "").strip().lower()
    normalized_message = normalize_text(message)
    if not raw_text:
        return False

    if not normalized_message:
        return True

    if any(keyword in normalized_message for keyword in CUSTOMER_DOMAIN_KEYWORDS):
        return False

    compact_raw = re.sub(r"[^a-z0-9]", "", normalize_text(raw_text))
    if not compact_raw:
        return True

    if compact_raw.isdigit():
        return True

    if len(compact_raw) >= 4 and len(set(compact_raw)) <= 2:
        return True

    if has_repeated_short_pattern(compact_raw):
        return True

    if any(pattern in compact_raw for pattern in KEYBOARD_NOISE_PATTERNS):
        return True

    tokens = normalized_message.split()
    if len(compact_raw) <= 2 and compact_raw not in {"hi", "ok"}:
        return True

    if len(tokens) == 1 and len(compact_raw) >= 4:
        return True

    no_vowel_tokens = [
        token for token in tokens
        if len(token) >= 3 and not has_vietnamese_or_latin_vowel(token)
    ]
    if tokens and len(no_vowel_tokens) / len(tokens) >= 0.6:
        return True

    if len(tokens) == 1 and len(tokens[0]) >= 12 and not has_vietnamese_or_latin_vowel(tokens[0]):
        return True

    return False


def make_response(
    response_text,
    *,
    intent="GENERAL_SUPPORT",
    confidence=0.0,
    next_status=STATUS_AI_SUPPORTING,
    actions=None,
    buttons=None,
    meta=None,
):
    return {
        "response": response_text,
        "intent": intent,
        "confidence": round(float(confidence), 2),
        "nextStatus": next_status,
        "actions": actions or [],
        "buttons": buttons or [],
        "meta": meta or {},
    }


def is_blocked_question(message):
    return any(keyword in message for keyword in BLOCKED_KEYWORDS)


def is_order_support_question(message):
    return any(keyword in message for keyword in ORDER_KEYWORDS)


def detect_agent_request_intent(message):
    normalized_message = normalize_text(message)
    if not normalized_message:
        return 0.0

    intent_signals = AGENT_REQUEST_HINTS + LOW_CONFIDENCE_HINTS
    if not any(signal in normalized_message for signal in intent_signals):
        return 0.0

    scores = []
    for phrase in AGENT_REQUEST_PHRASES:
        if phrase in normalized_message:
            scores.append(0.98)
            continue
        scores.append(SequenceMatcher(None, normalized_message, phrase).ratio())

    best_ratio = max(scores) if scores else 0.0
    hint_score = 0.0
    if any(hint in normalized_message for hint in AGENT_REQUEST_HINTS):
        hint_score += 0.2
    if any(hint in normalized_message for hint in LOW_CONFIDENCE_HINTS):
        hint_score += 0.1
    if "khong" in normalized_message and "bot" in normalized_message:
        hint_score += 0.15
    return min(0.99, max(best_ratio, best_ratio + hint_score))


def is_explicit_agent_request(message):
    normalized_message = normalize_text(message)
    if not normalized_message:
        return False
    return any(phrase in normalized_message for phrase in AGENT_REQUEST_PHRASES)


def get_rule_based_response(message):
    msg = normalize_text(message)

    if is_blocked_question(msg):
        return make_response(
            BLOCKED_RESPONSE,
            intent="BLOCKED",
            confidence=1.0,
            next_status=STATUS_AI_SUPPORTING,
        )

    if is_order_support_question(msg):
        return make_response(
            ORDER_SUPPORT_RESPONSE,
            intent="ORDER_SUPPORT",
            confidence=0.95,
            next_status=STATUS_AI_SUPPORTING,
        )

    if any(k in msg for k in ["chao", "hello", "hi", "helo"]):
        return make_response(
            (
                "Xin chào! Tôi là Trợ lý AI của Elora Fashion.\n"
                "Tôi có thể hỗ trợ bạn tư vấn sản phẩm, chính sách đổi trả, hoặc thông tin giao hàng. "
                "Bạn cần tôi giúp gì hôm nay ạ? (Hoặc bạn có thể bấm 'Gặp nhân viên' ở trên để trò chuyện với tư vấn viên)"
            ),
            intent="GREETING",
            confidence=0.9,
        )

    if any(k in msg for k in ["doi", "tra", "hoan tien"]):
        return make_response(
            (
                "Chính sách đổi trả của Elora Fashion như sau ạ:\n"
                "1. Hỗ trợ đổi trả sản phẩm trong vòng 7 ngày kể từ ngày nhận hàng.\n"
                "2. Sản phẩm phải còn nguyên tem mác, chưa qua sử dụng hay giặt là.\n"
                "3. Vui lòng giữ lại hóa đơn mua hàng.\n"
                "Bạn có thể mang qua cửa hàng trực tiếp hoặc gửi ship về cho shop nhé!"
            ),
            intent="RETURN_POLICY",
            confidence=0.9,
        )

    if any(k in msg for k in ["ship", "van chuyen", "giao hang", "phi"]):
        return make_response(
            (
                "Elora Fashion có chính sách giao hàng toàn quốc:\n"
                "- Phí vận chuyển sẽ được hệ thống tính tự động tại trang thanh toán dựa trên địa chỉ nhận hàng của bạn.\n"
                "- Đơn hàng trên 5.000.000đ sẽ được miễn phí ship.\n"
                "- Cửa hàng có tích hợp hệ thống Giao Hàng Tiết Kiệm để đảm bảo chi phí vận chuyển tối ưu nhất.\n"
                "- Thời gian giao hàng: Nội thành Hà Nội 1-2 ngày; các tỉnh thành khác khoảng 3-5 ngày."
            ),
            intent="SHIPPING_POLICY",
            confidence=0.9,
        )

    if any(k in msg for k in ["dia chi", "o dau", "cua hang", "shop"]):
        return make_response(
            (
                "Cửa hàng của Elora Fashion hiện tại tọa lạc tại 603 Lạc Long Quân, Tây Hồ, Hà Nội.\n"
                "Bạn có thể xem trực tiếp các mẫu sản phẩm mới nhất ngay trên website này "
                "và đặt hàng nhanh chóng bằng cách thêm sản phẩm vào giỏ hàng."
            ),
            intent="STORE_INFO",
            confidence=0.85,
        )

    if any(k in msg for k in ["giam gia", "voucher", "khuyen mai", "km"]):
        return make_response(
            (
                "Elora Fashion hiện có rất nhiều chương trình ưu đãi tri ân khách hàng. "
                "Bạn hãy kiểm tra các mã giảm giá có sẵn trong ví voucher tại trang Thanh toán nhé!"
            ),
            intent="PROMOTION",
            confidence=0.85,
        )

    if any(k in msg for k in ["dat hang", "mua hang", "mua ngay", "them vao gio"]):
        return make_response(
            (
                "Bạn có thể chọn sản phẩm phù hợp, bấm vào trang chi tiết sản phẩm để chọn size/màu "
                "rồi thêm vào giỏ hàng. Sau đó vào trang Thanh toán để đặt hàng nhé."
            ),
            intent="PLACE_ORDER",
            confidence=0.9,
        )

    if any(k in msg for k in ["quan", "ao", "vay", "dam", "san pham", "size"]):
        return make_response(
            (
                "Elora Fashion có rất nhiều mẫu sản phẩm cao cấp, từ đầm công sở, đầm thiết kế, váy dài "
                "đến các loại áo sơ mi và quần tây sang trọng.\n"
                "Bạn có thể truy cập trang danh sách 'Sản phẩm' để lựa chọn mẫu phù hợp nhất và chọn size phù hợp dựa trên bảng thông tin chi tiết của mỗi sản phẩm nhé."
            ),
            intent="PRODUCT_SUPPORT",
            confidence=0.8,
        )

    api_status_msg = " [Lưu ý: Hệ thống đang chạy ở chế độ offline]" if not GEMINI_API_KEY else ""
    return make_response(
        (
            f"Cảm ơn bạn đã quan tâm đến Elora Fashion!{api_status_msg}\n"
            "Hiện tại tôi có thể hỗ trợ các thông tin cơ bản về chính sách đổi trả (7 ngày), phí ship (miễn phí cho đơn trên 5.000.000đ) hoặc địa chỉ.\n"
            "Để được hỗ trợ tốt nhất về chi tiết đơn hàng hoặc tư vấn chuyên sâu, "
            "bạn vui lòng bấm nút 'Gặp nhân viên' ở thanh tiêu đề để chuyển sang trò chuyện trực tiếp với nhân viên tư vấn của chúng tôi nhé!"
        ),
        intent="FALLBACK",
        confidence=0.45,
        meta={"fallbackCountIncrement": 1},
    )


def get_admin_rule_based_response(message="", admin_context="", admin_data=None):
    realtime_context = build_admin_realtime_context(admin_context, admin_data)
    inventory_context = ""
    has_structured_inventory = isinstance(admin_data, dict) and any(
        isinstance(admin_data.get(key), list) and admin_data.get(key)
        for key in ["products", "productVariants", "variants"]
    )
    if not has_structured_inventory:
        inventory_context = build_admin_inventory_context()

    sections = [section for section in [realtime_context, inventory_context] if section]
    if sections:
        return make_response(
            "\n\n".join(sections),
            intent="ADMIN_SUPPORT",
            confidence=0.85,
            next_status=STATUS_AI_SUPPORTING,
        )

    return make_response(
        "Chưa thể lấy dữ liệu tại thời điểm này.",
        intent="ADMIN_NO_DATA",
        confidence=1.0,
        next_status=STATUS_AI_SUPPORTING,
    )


def generate_admin_proactive_digest(admin_context="", admin_data=None, include_auto_header=True):
    generated_at = pick_first(
        admin_data if isinstance(admin_data, dict) else {},
        ["generatedAt", "generated_at", "timestamp", "capturedAt"],
        datetime.now().astimezone().isoformat(),
    )
    return make_response(
        build_proactive_admin_digest(admin_context, admin_data, include_auto_header=include_auto_header),
        intent="ADMIN_PROACTIVE_DIGEST",
        confidence=1.0,
        next_status=STATUS_AI_SUPPORTING,
        actions=["SCHEDULE_NEXT_ADMIN_DIGEST"],
        meta={
            "proactive": True,
            "pollIntervalMinutes": PROACTIVE_ADMIN_INTERVAL_MINUTES,
            "pollIntervalSeconds": PROACTIVE_ADMIN_INTERVAL_MINUTES * 60,
            "generatedAt": generated_at,
        },
    )


def is_admin_summary_request(message):
    normalized_message = normalize_text(message)
    if not normalized_message:
        return False
    return any(keyword in normalized_message for keyword in ADMIN_SUMMARY_REQUEST_KEYWORDS)


def build_contents(history, user_message):
    contents = []
    for item in history:
        role = "user" if item.get("role") == "user" else "model"
        content_text = item.get("content", "")
        if content_text:
            contents.append({"role": role, "parts": [{"text": content_text}]})

    contents.append({"role": "user", "parts": [{"text": user_message}]})
    return contents


def build_system_instruction(is_admin=False, admin_context="", admin_data=None):
    if is_admin:
        base_prompt = load_text_file("prompts/admin_system_prompt.txt")
        extra_realtime_sections = []
        admin_realtime_context = build_admin_realtime_context(admin_context, admin_data)
        has_structured_inventory = isinstance(admin_data, dict) and any(
            isinstance(admin_data.get(key), list) and admin_data.get(key)
            for key in ["products", "productVariants", "variants"]
        )
        inventory_context = "" if has_structured_inventory else build_admin_inventory_context()
        if admin_realtime_context:
            extra_realtime_sections.append(admin_realtime_context)
        if inventory_context:
            extra_realtime_sections.append(inventory_context)

        if extra_realtime_sections:
            combined_context = "\n\n".join(extra_realtime_sections)
            return (
                f"{base_prompt}\n\n"
                "RÀNG BUỘC BỔ SUNG:\n"
                "- Chỉ được trả lời dựa trên đúng dữ liệu realtime bên dưới.\n"
                "- Không được thêm bất kỳ đầu việc, cảnh báo hay thực thể nào không có trong dữ liệu.\n"
                "- Nếu người dùng hỏi rộng hơn dữ liệu hiện có, phải nói rõ phạm vi dữ liệu đang có.\n"
                "- Khi người dùng hỏi số lượng còn lại của sản phẩm, ưu tiên dùng phần dữ liệu tồn kho sản phẩm realtime nếu có.\n"
                "- Khi liệt kê sản phẩm, phải gắn link chi tiết đúng của từng sản phẩm nếu dữ liệu có link đó.\n"
                "- Với câu hỏi về số lượng của từng sản phẩm, ưu tiên link chi tiết sản phẩm; không ưu tiên link trang quản lý tổng quan.\n"
                "- Chỉ trỏ sang link trang quản lý sản phẩm khi người dùng muốn xem toàn bộ danh sách hoặc màn hình quản trị tổng hợp.\n\n"
                f"DỮ LIỆU HỆ THỐNG THỰC TẾ (REALTIME):\n{combined_context}"
            ).strip()

        return base_prompt.strip()
    base_prompt = load_text_file("prompts/system_prompt.txt")
    product_prompt = build_featured_products_prompt()
    return f"{base_prompt}\n\n{product_prompt}".strip()


def build_agent_confirmation_response(confidence):
    return make_response(
        AGENT_CONFIRMATION_RESPONSE,
        intent="REQUEST_AGENT",
        confidence=confidence,
        next_status=STATUS_WAITING_AGENT_CONFIRMATION,
        actions=["SHOW_AGENT_CONFIRMATION"],
        buttons=AGENT_CONFIRMATION_BUTTONS,
    )


def build_nonsense_agent_response():
    return make_response(
        NONSENSE_AGENT_RESPONSE,
        intent="NONSENSE_MESSAGE",
        confidence=1.0,
        next_status=STATUS_WAITING_AGENT,
        actions=["ENQUEUE_AGENT_REQUEST"],
        meta={"autoEscalated": True, "reason": "nonsense_message"},
    )


def handle_chat_action(action, current_status):
    if action == "REQUEST_AGENT_CONFIRMED":
        return make_response(
            AGENT_WAITING_RESPONSE,
            intent="REQUEST_AGENT_CONFIRMED",
            confidence=1.0,
            next_status=STATUS_WAITING_AGENT,
            actions=["ENQUEUE_AGENT_REQUEST"],
        )

    if action == "CONTINUE_WITH_AI":
        return make_response(
            "Tôi sẽ tiếp tục hỗ trợ bạn. Bạn cần thêm thông tin gì ạ?",
            intent="CONTINUE_WITH_AI",
            confidence=1.0,
            next_status=STATUS_AI_SUPPORTING,
        )

    if current_status == STATUS_WAITING_AGENT_CONFIRMATION:
        return make_response(
            AGENT_CONFIRMATION_RESPONSE,
            intent="REQUEST_AGENT",
            confidence=0.8,
            next_status=STATUS_WAITING_AGENT_CONFIRMATION,
            actions=["SHOW_AGENT_CONFIRMATION"],
            buttons=AGENT_CONFIRMATION_BUTTONS,
        )

    return None


def generate_chat_response(user_message, history, action="", chat_status="", is_admin=False, admin_context="", admin_data=None):
    current_status = (chat_status or STATUS_AI_SUPPORTING).strip() or STATUS_AI_SUPPORTING
    normalized_message = normalize_text(user_message)

    if is_admin:
        is_auto_digest_action = action.strip().upper() in ADMIN_PROACTIVE_DIGEST_ACTIONS
        if is_auto_digest_action or is_admin_summary_request(user_message):
            return generate_admin_proactive_digest(
                admin_context,
                admin_data,
                include_auto_header=is_auto_digest_action,
            )

    if not is_admin:
        action_response = handle_chat_action(action.strip(), current_status)
        if action_response:
            return action_response

    if current_status in CUSTOMER_VISIBLE_AGENT_STATUSES:
        return make_response(
            AGENT_ALREADY_SUPPORTING_RESPONSE,
            intent="AGENT_ACTIVE",
            confidence=1.0,
            next_status=current_status,
            actions=["WAIT_FOR_AGENT"],
        )

    if current_status == STATUS_AGENT_ASSIGNED:
        return make_response(
            "Nhân viên đã được gán cho phiên này và đang chuẩn bị tiếp nhận. Vui lòng chờ trong giây lát.",
            intent="AGENT_ASSIGNED",
            confidence=1.0,
            next_status=current_status,
            actions=["WAIT_FOR_AGENT"],
        )

    if current_status == STATUS_WAITING_AGENT:
        return make_response(
            AGENT_WAITING_RESPONSE,
            intent="WAITING_AGENT",
            confidence=1.0,
            next_status=current_status,
            actions=["WAIT_FOR_AGENT"],
        )

    if not is_admin:
        if is_explicit_agent_request(user_message):
            return build_agent_confirmation_response(0.98)
        if is_nonsense_message(user_message):
            return build_nonsense_agent_response()

    if not GEMINI_API_KEY:
        print("GEMINI_API_KEY is not set, falling back to rule-based parser.")
        return get_rule_based_response(user_message) if not is_admin else get_admin_rule_based_response(user_message, admin_context, admin_data)

    try:
        payload = {
            "systemInstruction": {"parts": [{"text": build_system_instruction(is_admin, admin_context, admin_data)}]},
            "contents": build_contents(history, user_message),
        }

        print(f"[Gemini] Calling model={GEMINI_MODEL}, msg='{user_message[:50]}'")
        response = requests.post(
            build_gemini_url(GEMINI_MODEL),
            json=payload,
            headers={"Content-Type": "application/json"},
            timeout=30,
        )

        if response.status_code == 429 and GEMINI_FALLBACK_MODEL and GEMINI_FALLBACK_MODEL != GEMINI_MODEL:
            print(f"[Gemini] Quota hit for {GEMINI_MODEL}, retrying with {GEMINI_FALLBACK_MODEL}")
            response = requests.post(
                build_gemini_url(GEMINI_FALLBACK_MODEL),
                json=payload,
                headers={"Content-Type": "application/json"},
                timeout=30,
            )

        if response.status_code == 200:
            res_data = response.json()
            try:
                reply = res_data["candidates"][0]["content"]["parts"][0]["text"]
                print(f"[Gemini] OK, reply length={len(reply)}")
                return make_response(
                    reply,
                    intent="GENERAL_SUPPORT",
                    confidence=0.9,
                    next_status=STATUS_AI_SUPPORTING,
                )
            except (KeyError, IndexError):
                print("[Gemini] Failed to parse response:", res_data)
                return get_rule_based_response(user_message) if not is_admin else get_admin_rule_based_response(user_message, admin_context, admin_data)

        print(f"[Gemini] API error {response.status_code}: {response.text[:300]}")
        if response.status_code == 429:
            return make_response(
                (
                    "Hệ thống AI đang chạm giới hạn quota của model hiện tại. "
                    "Bạn vui lòng thử lại sau ít phút hoặc chuyển sang trò chuyện với nhân viên nhé."
                ),
                intent="MODEL_QUOTA",
                confidence=1.0,
                next_status=STATUS_AI_SUPPORTING,
            )
        if response.status_code == 503:
            return make_response(
                "Máy chủ AI của Google hiện đang quá tải (lỗi 503). Bạn vui lòng thử lại sau ít phút nhé!",
                intent="MODEL_UNAVAILABLE",
                confidence=1.0,
                next_status=STATUS_AI_SUPPORTING,
            )
        return get_rule_based_response(user_message) if not is_admin else get_admin_rule_based_response(user_message, admin_context, admin_data)
    except requests.exceptions.Timeout:
        print("[Gemini] TIMEOUT - model took too long")
        return get_rule_based_response(user_message) if not is_admin else get_admin_rule_based_response(user_message, admin_context, admin_data)
    except Exception as exc:
        print(f"[Gemini] Exception: {type(exc).__name__}: {exc}")
        return get_rule_based_response(user_message) if not is_admin else get_admin_rule_based_response(user_message, admin_context, admin_data)
