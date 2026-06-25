import requests, os
from dotenv import load_dotenv
load_dotenv()
key = os.environ.get("GEMINI_API_KEY")
url = f"https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key={key}"
system_instruction = (
            "Bạn là trợ lý AI thân thiện, chuyên nghiệp của cửa hàng thời trang Elora Fashion. "
            "Hãy trả lời bằng tiếng Việt lịch sự, ngắn gọn và hữu ích. "
            "Tập trung tư vấn về sản phẩm thời trang cao cấp như đầm thiết kế, váy, áo sơ mi, quần tây. "
            "Thông tin quan trọng cần nhớ:\n"
            "- Chính sách đổi trả: đổi trả trong vòng 7 ngày kể từ khi nhận hàng, sản phẩm còn nguyên tem mác chưa qua sử dụng.\n"
            "- Phí vận chuyển: đồng giá 30.000đ toàn quốc, miễn phí ship cho đơn hàng từ 1.000.000đ trở lên.\n"
            "- Nếu khách hàng hỏi về đơn hàng cụ thể, tài khoản của họ hoặc muốn trao đổi với nhân viên, hãy khuyên họ bấm nút 'Gặp nhân viên' ở phía trên để được hỗ trợ tốt nhất."
        )
payload = {
    "systemInstruction": {"parts": [{"text": system_instruction}]},
    "contents": [{"role": "user", "parts": [{"text": "1 + 10 bằng mấy"}]}]
}
res = requests.post(url, json=payload)
print(res.json()["candidates"][0]["content"]["parts"][0]["text"])
