# Cài đặt và chạy trên macOS

## Yêu cầu

- Python 3.10 trở lên
- `pip`

## 1. Mở terminal và vào project

```bash
cd ai-service
```

## 2. Kiểm tra Python

```bash
python3 --version
```

Nếu máy chưa có Python, có thể cài bằng Homebrew:

```bash
brew install python
```

## 3. Tạo môi trường ảo

```bash
python3 -m venv venv
```

## 4. Kích hoạt môi trường ảo

```bash
source venv/bin/activate
```

Sau khi kích hoạt thành công, terminal thường sẽ hiện thêm `(venv)`.

## 5. Cài thư viện

```bash
pip install -r requirements.txt
```

## 6. Tạo file `.env`

Tạo file `.env` từ `.env.example` rồi cập nhật giá trị thật:

```env
GEMINI_API_KEY=your_gemini_api_key_here
PORT=5005
```

## 7. Chạy ứng dụng

```bash
python app.py
```

App mặc định chạy tại:

```text
http://127.0.0.1:5005
```

## 8. Thoát môi trường ảo

```bash
deactivate
```

## Lỗi thường gặp

### Không chạy được `python`

Thử:

```bash
python3 app.py
```

### Thiếu package

Chạy lại:

```bash
pip install -r requirements.txt
```

### Chưa có biến môi trường `GEMINI_API_KEY`

Kiểm tra file `.env` đã có giá trị thật cho:

```env
GEMINI_API_KEY=...
```
