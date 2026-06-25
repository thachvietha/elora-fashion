import os
import requests
from flask import Flask, request, jsonify
from flask_cors import CORS
from dotenv import load_dotenv

# Load env variables from .env if exists
load_dotenv()

app = Flask(__name__)
CORS(app)

GEMINI_API_KEY = os.environ.get("GEMINI_API_KEY")

# Rule-based fallback response when Gemini is offline or API key is not configured
def get_rule_based_response(message):
    msg = message.lower().strip()
    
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
            "- Cửa hàng có tích hợp hệ thống Giao Hàng Tiết Kiệm để đảm bảo chi phí vận chuyển tối ưu nhất.\n"
            "- Thời gian giao hàng: Nội thành Hà Nội 1-2 ngày; các tỉnh thành khác khoảng 3-5 ngày."
        )
        
    if any(k in msg for k in ["địa chỉ", "ở đâu", "cửa hàng", "shop"]):
        return (
            "Cửa hàng của Elora Fashion hiện tại tọa lạc tại thành phố Hà Nội. 📍\n"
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
        
    # Default message indicating Gemini is offline/unconfigured
    api_status_msg = " [Lưu ý: Hệ thống đang chạy ở chế độ offline]" if not GEMINI_API_KEY else ""
    return (
        f"Cảm ơn bạn đã quan tâm đến Elora Fashion!{api_status_msg}\n"
        "Hiện tại tôi có thể hỗ trợ các thông tin cơ bản về chính sách đổi trả (7 ngày), phí ship (tính tự động theo địa chỉ) hoặc địa chỉ.\n"
        "Để được hỗ trợ tốt nhất về chi tiết đơn hàng hoặc tư vấn chuyên sâu, "
        "bạn vui lòng bấm nút 'Gặp nhân viên' ở thanh tiêu đề để chuyển sang trò chuyện trực tiếp với nhân viên tư vấn của chúng tôi nhé!"
    )

@app.route("/api/chat", methods=["POST"])
def chat():
    data = request.get_json() or {}
    user_message = data.get("message", "").strip()
    history = data.get("history", [])

    if not user_message:
        return jsonify({"response": "Tôi có thể giúp gì cho bạn?"}), 200

    # If GEMINI_API_KEY is not defined, use the rule-based response
    if not GEMINI_API_KEY:
        print("GEMINI_API_KEY is not set, falling back to rule-based parser.")
        reply = get_rule_based_response(user_message)
        return jsonify({"response": reply}), 200

    try:
        # Build contents structure for Gemini REST API
        contents = []
        for h in history:
            role = "user" if h.get("role") == "user" else "model"
            content_text = h.get("content", "")
            if content_text:
                contents.append({
                    "role": role,
                    "parts": [{"text": content_text}]
                })
        
        # Append current user message
        contents.append({
            "role": "user",
            "parts": [{"text": user_message}]
        })

        system_instruction = (
            "Bạn là trợ lý AI thân thiện, chuyên nghiệp của cửa hàng thời trang Elora Fashion. "
            "Hãy trả lời bằng tiếng Việt lịch sự, ngắn gọn và hữu ích. "
            "Thông tin quan trọng cần nhớ:\n"
            "- Chính sách đổi trả: đổi trả trong vòng 7 ngày kể từ khi nhận hàng.\n"
            "- Phí vận chuyển: Sẽ được tính tự động tại trang thanh toán dựa vào địa chỉ nhận hàng cụ thể của khách (có tích hợp API Giao Hàng Tiết Kiệm).\n"
            "- Nếu khách cần tư vấn chi tiết đơn hàng, hãy khuyên họ bấm 'Gặp nhân viên'.\n\n"
        )

        try:
            # Fetch real products from backend
            prod_res = requests.get("http://localhost:8386/api/v1/customer/san-pham/ban-chay", timeout=5)
            if prod_res.status_code == 200:
                prods = prod_res.json().get("data", [])
                if prods:
                    system_instruction += "Danh sách một số sản phẩm nổi bật hiện có tại cửa hàng (dùng để gợi ý khi khách hỏi mua):\n"
                    for p in prods[:5]:
                        name = p.get("tenSanPham", "Sản phẩm")
                        gia_goc = p.get("maxGiaBan", 0)
                        gia_ban = p.get("maxGiaBanSauGiam", gia_goc)
                        img = p.get("duongDanAnh", "")
                        pid = p.get("id", "")
                        # Frontend URL format is usually /customer/products/{id}
                        link = f"/customer/products/{pid}"
                        system_instruction += f"- Tên: {name}\n"
                        system_instruction += f"  Giá gốc: {gia_goc:,.0f} VNĐ, Giá sau giảm: {gia_ban:,.0f} VNĐ\n"
                        system_instruction += f"  Hình ảnh: ![{name}]({img})\n"
                        system_instruction += f"  Link chi tiết: {link}\n"
                    system_instruction += "\nLưu ý: Khi người dùng hỏi sản phẩm, HÃY GỬI KÈM MÃ MARKDOWN HÌNH ẢNH `![Tên](Link)` và link chi tiết sản phẩm để hiển thị trực quan nhất. Đừng trả lời chung chung!\n"
        except Exception as e:
            print(f"Lỗi khi lấy sản phẩm: {e}")

        payload = {
            "systemInstruction": {
                "parts": [{"text": system_instruction}]
            },
            "contents": contents
        }

        # Call Gemini REST API - dùng gemini-2.5-flash (ổn định, nhanh)
        GEMINI_MODEL = os.environ.get("GEMINI_MODEL", "gemini-2.5-flash")
        gemini_url = f"https://generativelanguage.googleapis.com/v1beta/models/{GEMINI_MODEL}:generateContent?key={GEMINI_API_KEY}"
        print(f"[Gemini] Calling model={GEMINI_MODEL}, msg='{user_message[:50]}'")
        response = requests.post(gemini_url, json=payload, headers={"Content-Type": "application/json"}, timeout=30)
        
        if response.status_code == 200:
            res_data = response.json()
            try:
                reply = res_data["candidates"][0]["content"]["parts"][0]["text"]
                print(f"[Gemini] OK, reply length={len(reply)}")
                return jsonify({"response": reply}), 200
            except (KeyError, IndexError):
                print("[Gemini] Failed to parse response:", res_data)
                reply = get_rule_based_response(user_message)
                return jsonify({"response": reply}), 200
        else:
            print(f"[Gemini] API error {response.status_code}: {response.text[:300]}")
            if response.status_code == 429:
                reply = "Hệ thống AI đang nhận quá nhiều yêu cầu cùng lúc (vượt quá 5 tin nhắn/phút). Bạn vui lòng đợi khoảng 1 phút rồi chat tiếp nhé! Trong lúc chờ, bạn có thể tham khảo các sản phẩm của Elora Fashion."
            elif response.status_code == 503:
                reply = "Máy chủ AI của Google hiện đang quá tải (lỗi 503). Bạn vui lòng thử lại sau ít phút nhé!"
            else:
                reply = get_rule_based_response(user_message)
            return jsonify({"response": reply}), 200

    except requests.exceptions.Timeout:
        print("[Gemini] TIMEOUT - model took too long")
        reply = get_rule_based_response(user_message)
        return jsonify({"response": reply}), 200
    except Exception as e:
        print(f"[Gemini] Exception: {type(e).__name__}: {e}")
        reply = get_rule_based_response(user_message)
        return jsonify({"response": reply}), 200

if __name__ == "__main__":
    port = int(os.environ.get("PORT", 5005))
    app.run(host="0.0.0.0", port=port, debug=True)
