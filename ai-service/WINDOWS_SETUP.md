# Cài đặt và chạy trên Windows

## Yêu cầu

- Python 3.10 trở lên
- `pip`

## 1. Mở terminal và vào project

Dùng `Command Prompt` hoặc `PowerShell`, sau đó vào thư mục project:

```powershell
cd ai-service
```

## 2. Kiểm tra Python

```powershell
python --version
```

Nếu chưa có Python:

1. Tải từ https://www.python.org/downloads/windows/
2. Khi cài, nhớ chọn `Add Python to PATH`

## 3. Tạo môi trường ảo

```powershell
python -m venv venv
```

## 4. Kích hoạt môi trường ảo

Nếu dùng `Command Prompt`:

```cmd
venv\Scripts\activate
```

Nếu dùng `PowerShell`:

```powershell
.\venv\Scripts\Activate.ps1
```

Nếu PowerShell báo lỗi quyền chạy script, chạy:

```powershell
Set-ExecutionPolicy -Scope CurrentUser RemoteSigned
```

Sau đó kích hoạt lại:

```powershell
.\venv\Scripts\Activate.ps1
```

## 5. Cài thư viện

```powershell
pip install -r requirements.txt
```

## 6. Tạo file `.env`

Tạo file `.env` từ `.env.example` rồi cập nhật giá trị thật:

```env
GEMINI_API_KEY=your_gemini_api_key_here
PORT=5005
```

## 7. Chạy ứng dụng

```powershell
python app.py
```

App mặc định chạy tại:

```text
http://127.0.0.1:5005
```

## 8. Thoát môi trường ảo

```powershell
deactivate
```

## Lỗi thường gặp

### Không chạy được `python`

Kiểm tra lại Python đã được thêm vào `PATH` chưa.

### Thiếu package

Chạy lại:

```powershell
pip install -r requirements.txt
```

### Chưa có biến môi trường `GEMINI_API_KEY`

Kiểm tra file `.env` đã có giá trị thật cho:

```env
GEMINI_API_KEY=...
```
