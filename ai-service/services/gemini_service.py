import os

import requests
from dotenv import load_dotenv

from services.product_service import build_featured_products_prompt
from utils.helper import load_text_file


load_dotenv()

GEMINI_API_KEY = os.environ.get("GEMINI_API_KEY")
GEMINI_MODEL = os.environ.get("GEMINI_MODEL", "gemini-2.5-flash")
GEMINI_FALLBACK_MODEL = os.environ.get("GEMINI_FALLBACK_MODEL", "gemini-3.1-flash-lite")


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


def is_blocked_question(message):
    return any(keyword in message for keyword in BLOCKED_KEYWORDS)


def is_order_support_question(message):
    return any(keyword in message for keyword in ORDER_KEYWORDS)


def get_rule_based_response(message):
    msg = message.lower().strip()

    if is_blocked_question(msg):
        return BLOCKED_RESPONSE

    if is_order_support_question(msg):
        return ORDER_SUPPORT_RESPONSE

    if any(k in msg for k in ["chào", "hello", "hi", "helo"]):
        return (
            "Xin chào! Tôi là Trợ lý AI của Elora Fashion. ✨\n"
            "Tôi có thể hỗ trợ bạn tư vấn sản phẩm, chính sách đổi trả, hoặc thông tin giao hàng. "
            "Bạn cần tôi giúp gì hôm nay ạ? (Hoặc bạn có thể bấm 'Gặp nhân viên' ở trên để trò chuyện với tư vấn viên)"
        )

    if any(k in msg for k in ["đổi", "trả", "hoàn tiền", "doi tra"]):
        return (
            "Chính sách đổi trả của Elora Fashion như sau ạ:\n"
            "1. Hỗ trợ đổi trả sản phẩm trong vòng 7 ngày kể từ ngày nhận hàng.\n"
            "2. Sản phẩm phải còn nguyên tem mác, chưa qua sử dụng hay giặt là.\n"
            "3. Vui lòng giữ lại hóa đơn mua hàng.\n"
            "Bạn có thể mang qua cửa hàng trực tiếp hoặc gửi ship về cho shop nhé!"
        )

    if any(k in msg for k in ["ship", "vận chuyển", "giao hàng", "phí"]):
        return (
            "Elora Fashion có chính sách giao hàng toàn quốc:\n"
            "- Phí vận chuyển sẽ được hệ thống tính tự động tại trang thanh toán dựa trên địa chỉ nhận hàng của bạn.\n"
            "- Đơn hàng trên 5.000.000đ sẽ được miễn phí ship.\n"
            "- Cửa hàng có tích hợp hệ thống Giao Hàng Tiết Kiệm để đảm bảo chi phí vận chuyển tối ưu nhất.\n"
            "- Thời gian giao hàng: Nội thành Hà Nội 1-2 ngày; các tỉnh thành khác khoảng 3-5 ngày."
        )

    if any(k in msg for k in ["địa chỉ", "ở đâu", "cửa hàng", "shop"]):
        return (
            "Cửa hàng của Elora Fashion hiện tại tọa lạc tại 603 Lạc Long Quân, Tây Hồ, Hà Nội. 📍\n"
            "Bạn có thể xem trực tiếp các mẫu sản phẩm mới nhất ngay trên website này "
            "và đặt hàng nhanh chóng bằng cách thêm sản phẩm vào giỏ hàng."
        )

    if any(k in msg for k in ["giảm giá", "voucher", "khuyến mãi", "giam gia", "km"]):
        return (
            "Elora Fashion hiện có rất nhiều chương trình ưu đãi tri ân khách hàng. "
            "Bạn hãy kiểm tra các mã giảm giá có sẵn trong ví voucher tại trang Thanh toán nhé!"
        )

    if any(k in msg for k in ["quần", "áo", "váy", "đầm", "san pham", "sản phẩm", "size"]):
        return (
            "Elora Fashion có rất nhiều mẫu sản phẩm cao cấp, từ đầm công sở, đầm thiết kế, váy dài "
            "đến các loại áo sơ mi và quần tây sang trọng.\n"
            "Bạn có thể truy cập trang danh sách 'Sản phẩm' để lựa chọn mẫu phù hợp nhất và chọn size phù hợp dựa trên bảng thông tin chi tiết của mỗi sản phẩm nhé."
        )

    api_status_msg = " [Lưu ý: Hệ thống đang chạy ở chế độ offline]" if not GEMINI_API_KEY else ""
    return (
        f"Cảm ơn bạn đã quan tâm đến Elora Fashion!{api_status_msg}\n"
        "Hiện tại tôi có thể hỗ trợ các thông tin cơ bản về chính sách đổi trả (7 ngày), phí ship (miễn phí cho đơn trên 5.000.000đ) hoặc địa chỉ.\n"
        "Để được hỗ trợ tốt nhất về chi tiết đơn hàng hoặc tư vấn chuyên sâu, "
        "bạn vui lòng bấm nút 'Gặp nhân viên' ở thanh tiêu đề để chuyển sang trò chuyện trực tiếp với nhân viên tư vấn của chúng tôi nhé!"
    )


def build_contents(history, user_message):
    contents = []
    for item in history:
        role = "user" if item.get("role") == "user" else "model"
        content_text = item.get("content", "")
        if content_text:
            contents.append({"role": role, "parts": [{"text": content_text}]})

    contents.append({"role": "user", "parts": [{"text": user_message}]})
    return contents


def build_system_instruction():
    base_prompt = load_text_file("prompts/system_prompt.txt")
    product_prompt = build_featured_products_prompt()
    return f"{base_prompt}\n\n{product_prompt}".strip()


def generate_chat_response(user_message, history):
    if not GEMINI_API_KEY:
        print("GEMINI_API_KEY is not set, falling back to rule-based parser.")
        return get_rule_based_response(user_message)

    try:
        payload = {
            "systemInstruction": {"parts": [{"text": build_system_instruction()}]},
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
                return reply
            except (KeyError, IndexError):
                print("[Gemini] Failed to parse response:", res_data)
                return get_rule_based_response(user_message)

        print(f"[Gemini] API error {response.status_code}: {response.text[:300]}")
        if response.status_code == 429:
            return (
                "Hệ thống AI đang chạm giới hạn quota của model hiện tại. "
                "Bạn vui lòng thử lại sau ít phút hoặc chuyển sang trò chuyện với nhân viên nhé."
            )
        if response.status_code == 503:
            return "Máy chủ AI của Google hiện đang quá tải (lỗi 503). Bạn vui lòng thử lại sau ít phút nhé!"
        return get_rule_based_response(user_message)
    except requests.exceptions.Timeout:
        print("[Gemini] TIMEOUT - model took too long")
        return get_rule_based_response(user_message)
    except Exception as exc:
        print(f"[Gemini] Exception: {type(exc).__name__}: {exc}")
        return get_rule_based_response(user_message)
