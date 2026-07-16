# AI Service

API service viết bằng Flask.

## Hướng dẫn cài đặt và chạy

- macOS: [MAC_SETUP.md](/Users/leduchoa/code/datn/ai-service/MAC_SETUP.md:1)
- Windows: [WINDOWS_SETUP.md](/Users/leduchoa/code/datn/ai-service/WINDOWS_SETUP.md:1)

## Thông tin project

- Entry point: `app.py`
- Virtual environment folder: `venv/`
- Port mặc định: `5005`

## File môi trường

Tạo file `.env` từ `.env.example` rồi cập nhật giá trị thật:

```env
GEMINI_API_KEY=your_gemini_api_key_here
PORT=5005
CUSTOMER_WEB_BASE_URL=http://localhost:9980
CUSTOMER_CHAT_PRODUCT_PATH_TEMPLATE=/customer/products/{product_id}
INTERNAL_PRODUCT_DETAIL_PATH_TEMPLATE=/san-pham/{product_id}/chi-tiet
CUSTOMER_PRODUCTS_LIST_URL=http://localhost:9980/san-pham/danh-sach
DEFAULT_PROMPT_PRODUCT_LIMIT=10
LOW_STOCK_THRESHOLD=10
FORECAST_DAYS_THRESHOLD=7
URGENT_ORDER_WINDOW_HOURS=2
HIGH_VALUE_ORDER_THRESHOLD=5000000
PROACTIVE_ADMIN_INTERVAL_MINUTES=30
```

## Admin chat data

Luồng chat admin hỗ trợ thêm payload `adminData` trong request `POST /api/chat`.
Backend sẽ tự tổng hợp:
- đầu việc trong ngày
- cảnh báo sản phẩm sắp hết hàng
- phân loại đơn hàng cần xử lý gấp
- nội dung nhắc việc định kỳ cho admin mỗi 30 phút

Ví dụ khung dữ liệu:

```json
{
  "message": "Hôm nay tôi cần xử lý gì?",
  "isAdmin": true,
  "adminData": {
    "generatedAt": "2026-07-15T09:30:00+07:00",
    "links": {
      "orders": "http://localhost:3000/admin/orders",
      "refundRequests": "http://localhost:3000/admin/refunds",
      "pendingChats": "http://localhost:3000/admin/chats"
    },
    "orders": [],
    "products": [],
    "productVariants": [],
    "refundRequests": [],
    "returnRequests": [],
    "complaints": [],
    "chatSessions": [],
    "internalTasks": []
  }
}
```

## Admin proactive digest 30 phút

Service đã hỗ trợ sinh nội dung nhắc việc chủ động cho admin theo chu kỳ `30` phút mặc định.

Có 2 cách gọi:

1. Gọi route riêng `POST /api/chat/admin/proactive-summary`
2. Hoặc gọi `POST /api/chat` với:

```json
{
  "isAdmin": true,
  "action": "ADMIN_PROACTIVE_DIGEST",
  "adminData": {}
}
```

Response sẽ có:

- `response`: nội dung AI hỗ trợ Admin
- `meta.pollIntervalMinutes`: số phút giữa 2 lần nhắc
- `meta.pollIntervalSeconds`: số giây để frontend poll tiếp

Ví dụ frontend nên poll mỗi 30 phút và hiển thị message mới vào khung chat admin.

## Test auto-send nền

Để test việc service tự sinh message nền theo chu kỳ:

1. Đặt `.env`:

```env
PROACTIVE_ADMIN_INTERVAL_MINUTES=1
```

2. Tạo subscription:

```http
POST /api/chat/admin/proactive-subscriptions
Content-Type: application/json

{
  "sessionKey": "admin-test",
  "intervalMinutes": 1,
  "isAdmin": true,
  "adminData": {
    "generatedAt": "2026-07-16T10:00:00+07:00",
    "orders": [],
    "products": [],
    "productVariants": []
  }
}
```

3. Lấy message đã được sinh:

```http
GET /api/chat/admin/proactive-subscriptions/admin-test/messages?afterId=0
```

Nếu worker đang chạy, sau mỗi 1 phút sẽ có thêm message mới trong `messages`.
