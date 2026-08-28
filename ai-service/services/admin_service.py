import os
import re
from datetime import datetime, timedelta, timezone

try:
    from zoneinfo import ZoneInfo
except ImportError:
    ZoneInfo = None


LOW_STOCK_THRESHOLD = int(os.environ.get("LOW_STOCK_THRESHOLD", "10"))
FORECAST_DAYS_THRESHOLD = int(os.environ.get("FORECAST_DAYS_THRESHOLD", "7"))
URGENT_ORDER_WINDOW_HOURS = float(os.environ.get("URGENT_ORDER_WINDOW_HOURS", "2"))
HIGH_VALUE_ORDER_THRESHOLD = float(os.environ.get("HIGH_VALUE_ORDER_THRESHOLD", "5000000"))
PROACTIVE_ADMIN_INTERVAL_MINUTES = int(os.environ.get("PROACTIVE_ADMIN_INTERVAL_MINUTES", "30"))
ADMIN_PENDING_CHAT_URL = "http://localhost:9980/nhan-vien-chat?tab=tiepNhan"
VIETNAM_TZ = ZoneInfo("Asia/Ho_Chi_Minh") if ZoneInfo else timezone(timedelta(hours=7))

ENUM_LABELS = {
    # Trạng thái chat
    "AI_SUPPORTING": "AI đang hỗ trợ",
    "WAITING_AGENT_CONFIRMATION": "Chờ khách xác nhận gặp nhân viên",
    "WAITING_AGENT": "Đang chờ nhân viên tiếp nhận",
    "PENDING_AGENT": "Đang chờ nhân viên tiếp nhận",
    "AGENT_ASSIGNED": "Đã phân công nhân viên",
    "AGENT_SUPPORTING": "Nhân viên đang hỗ trợ",
    "WAITING_CUSTOMER": "Đang chờ khách phản hồi",
    "WAITING_AGENT_RESPONSE": "Đang chờ nhân viên phản hồi",
    "WAITING_RESPONSE": "Đang chờ phản hồi",
    "ENDED_BY_CUSTOMER": "Khách hàng đã kết thúc",
    "ENDED_BY_AGENT": "Nhân viên đã kết thúc",
    "ENDED_BY_TIMEOUT": "Đã kết thúc do quá thời gian chờ",
    "ENDED_BY_SYSTEM": "Hệ thống đã kết thúc",
    "CANCELLED": "Đã hủy",
    "REOPENED": "Đã mở lại",
    # Loại và trạng thái hóa đơn
    "TAI_QUAY": "Tại quầy",
    "TRUC_TUYEN": "Trực tuyến",
    "GIAO_HANG": "Giao hàng",
    "ONLINE": "Trực tuyến",
    "TAO_MOI": "Tạo mới",
    "CHO_XAC_NHAN": "Chờ xác nhận",
    "DA_XAC_NHAN": "Đã xác nhận",
    "CHO_GIAO_HANG": "Chờ giao hàng",
    "DANG_GIAO_HANG": "Đang giao hàng",
    "DA_GIAO_HANG": "Đã giao hàng",
    "DA_HOAN_THANH": "Đã hoàn thành",
    "COMPLETED": "Đã hoàn thành",
    "DA_HUY": "Đã hủy",
    # Mức ưu tiên
    "CRITICAL": "Khẩn cấp",
    "HIGH": "Cao",
    "MEDIUM": "Trung bình",
    "LOW": "Thấp",
}


def enum_label(value, default="Chưa rõ"):
    """Đổi mã enum thành nhãn tiếng Việt khi đưa vào nội dung chat."""
    if value is None:
        return default
    text = str(value).strip()
    if not text:
        return default
    return ENUM_LABELS.get(text.upper(), text)


def humanize_admin_context(context):
    """Ẩn mã enum nội bộ trong phần ngữ cảnh văn bản gửi từ backend."""
    text = (context or "").strip()
    if not text:
        return ""

    for code, label in ENUM_LABELS.items():
        # Backend đôi khi gửi cả nhãn và mã, ví dụ: "chờ xác nhận
        # (CHO_XAC_NHAN)". Khi đó chỉ giữ lại nhãn thân thiện.
        duplicate_pattern = re.compile(
            rf"(?i)({re.escape(label)})\s*\({re.escape(code)}\)"
        )
        text = duplicate_pattern.sub(r"\1", text)

        # Nếu context chỉ có mã enum thì đổi mã sang nhãn tiếng Việt.
        text = re.sub(rf"\b{re.escape(code)}\b", label, text)

    return text


def to_number(value, default=0):
    if value is None:
        return default
    try:
        return float(value)
    except (TypeError, ValueError):
        return default


def pick_first(mapping, keys, default=None):
    for key in keys:
        if key in mapping and mapping.get(key) is not None:
            return mapping.get(key)
    return default


def format_time_short(time_str):
    """Chuẩn hoá chuỗi thời gian về HH:MM. Hỗ trợ: '16:01:33.475480', '16:01:33', '16:01', datetime."""
    if not time_str:
        return ""
    if isinstance(time_str, str):
        match = re.match(r"(\d{1,2}):(\d{2})", time_str.strip())
        if match:
            return f"{int(match.group(1)):02d}:{match.group(2)}"
        return time_str
    try:
        return time_str.strftime("%H:%M")
    except Exception:
        return str(time_str)


def ensure_list(value):
    if isinstance(value, list):
        return value
    if isinstance(value, dict):
        nested_data = value.get("data")
        if isinstance(nested_data, list):
            return nested_data
        nested_items = value.get("items")
        if isinstance(nested_items, list):
            return nested_items
    return []


def parse_datetime(value):
    if not value or not isinstance(value, str):
        return None

    normalized = value.strip()
    if not normalized:
        return None

    if normalized.endswith("Z"):
        normalized = normalized[:-1] + "+00:00"

    try:
        parsed = datetime.fromisoformat(normalized)
    except ValueError:
        return None

    if parsed.tzinfo is None:
        return parsed.replace(tzinfo=VIETNAM_TZ)
    return parsed


def format_datetime(value):
    parsed = parse_datetime(value) if isinstance(value, str) else value
    if not parsed:
        return "Chưa rõ thời gian"
    return parsed.astimezone(VIETNAM_TZ).strftime("%d/%m/%Y %H:%M")


def hours_until(value, now=None):
    parsed = parse_datetime(value)
    if not parsed:
        return None
    reference = now or datetime.now(VIETNAM_TZ)
    return (parsed - reference).total_seconds() / 3600


def truthy(value):
    if isinstance(value, bool):
        return value
    if isinstance(value, (int, float)):
        return value != 0
    if isinstance(value, str):
        return value.strip().lower() in {"1", "true", "yes", "y", "co", "có", "done", "urgent", "vip"}
    return False


def build_item_link(item, fallback_link=""):
    return pick_first(
        item,
        [
            "link",
            "url",
            "detailUrl",
            "chiTietUrl",
            "detail_link",
            "path",
        ],
        fallback_link,
    )


def link_text(url, default_label="Xem chi tiết"):
    if not url:
        return ""
    if "/ban-hang" in url:
        label = "Danh sách tại quầy"
    elif "/hoa-don/" in url:
        label = "Chi tiết đơn hàng"
    elif "/san-pham/" in url and "/chi-tiet" in url:
        label = "Chi tiết sản phẩm"
    elif "/lich-lam-viec" in url:
        label = "Thiết lập lịch làm việc"
    elif "/nhan-vien-chat" in url:
        label = "Tiếp nhận chat"
    else:
        label = default_label
    return f"[{label}]({url})"


def build_admin_summary(admin_data):
    links = admin_data.get("links") if isinstance(admin_data.get("links"), dict) else {}

    orders = ensure_list(admin_data.get("orders"))
    product_variants = ensure_list(admin_data.get("productVariants") or admin_data.get("variants"))
    shift_schedules = ensure_list(admin_data.get("shiftSchedules") or admin_data.get("schedules"))
    chat_sessions = ensure_list(admin_data.get("chatSessions") or admin_data.get("pendingChats"))

    waiting_chats = [
        chat for chat in chat_sessions if normalize_status(chat, ["WAITING_AGENT", "PENDING_AGENT", "WAITING_RESPONSE"])
    ]
    counter_pending_orders = [
        order for order in orders
        if pick_first(order, ["summaryType", "typeGroup"], "") == "COUNTER_PENDING"
        or (
            str(pick_first(order, ["type", "loaiHoaDon"], "")).upper() == "TAI_QUAY"
            and normalize_status(order, ["TAO_MOI"])
        )
    ]
    online_incomplete_orders = [
        order for order in orders
        if pick_first(order, ["summaryType", "typeGroup"], "") == "ONLINE_INCOMPLETE"
        or (
            str(pick_first(order, ["type", "loaiHoaDon"], "")).upper() in {"TRUC_TUYEN", "GIAO_HANG", "ONLINE"}
            and not normalize_status(order, ["DA_HOAN_THANH", "DA_HUY", "COMPLETED", "CANCELLED"])
        )
    ]
    low_stock_details = [
        item for item in product_variants
        if int(to_number(pick_first(item, ["availableStock", "soLuong", "stock"], 0))) < 5
    ]
    shift_issue_types = {"NO_SCHEDULE_CREATED", "NO_EMPLOYEE_ASSIGNED", "ASSIGNED_BUT_NOT_RECEIVED"}
    shift_issues = [
        item for item in shift_schedules
        if normalize_status(item, shift_issue_types)
        or pick_first(item, ["issueType"], "") in shift_issue_types
    ]

    summary_items = [
        ("Hóa đơn tại quầy", len(counter_pending_orders), links.get("counterOrders") or links.get("counterOrdersUrl")),
        ("Hóa đơn online chưa hoàn thành", len(online_incomplete_orders), links.get("orders")),
        ("Sản phẩm chi tiết tồn dưới 5", len(low_stock_details), links.get("productDetails")),
        ("Ca/lịch làm cần bổ sung nhân viên", len(shift_issues), links.get("shiftSchedules")),
        ("Phiên chat đang chờ nhân viên", len(waiting_chats), links.get("pendingChats") or links.get("chatSessions") or ADMIN_PENDING_CHAT_URL),
    ]

    lines = ["TỔNG HỢP ĐẦU VIỆC TRONG NGÀY:"]

    has_data = False
    for label, count, link in summary_items:
        if count <= 0:
            continue
        has_data = True
        line = f"- {label}: {count}"
        if link:
            line += f" | {link_text(link, 'Xem danh sách')}"
        lines.append(line)

    if not has_data:
        lines.append("- Chưa có đầu việc nổi bật từ dữ liệu hiện tại.")

    return "\n".join(lines)


def normalize_status(item, expected_statuses):
    status = str(pick_first(item, ["status", "trangThai", "state"], "")).strip().upper()
    return status in {value.upper() for value in expected_statuses}


def is_due_today(value):
    parsed = parse_datetime(value)
    if not parsed:
        return False
    now = datetime.now(parsed.tzinfo)
    return parsed.date() == now.date()


def is_overdue(value):
    parsed = parse_datetime(value)
    if not parsed:
        return False
    now = datetime.now(parsed.tzinfo)
    return parsed < now


def classify_inventory_warning(item):
    real_stock = int(to_number(pick_first(item, ["realStock", "soLuongTon", "tonThucTe", "stock", "soLuong"], 0)))
    reserved_stock = int(
        to_number(
            pick_first(item, ["reservedStock", "soLuongGiuCho", "giuCho", "reservedQuantity"], 0)
        )
    )
    available_stock = int(
        to_number(
            pick_first(item, ["availableStock", "soLuongKhaDung", "tonKhaDung"], real_stock - reserved_stock)
        )
    )
    warning_threshold = int(
        to_number(
            pick_first(item, ["warningThreshold", "nguongCanhBao", "threshold"], LOW_STOCK_THRESHOLD)
        )
    )
    avg_daily_sales = to_number(
        pick_first(item, ["avgDailySales", "trungBinhBanMoiNgay", "averageDailySales"], 0)
    )

    days_remaining = None
    if avg_daily_sales > 0:
        days_remaining = round(available_stock / avg_daily_sales, 1)

    if available_stock <= 0:
        level = "Hết hàng"
    elif warning_threshold > 0 and available_stock <= max(1, warning_threshold * 0.2):
        level = "Khẩn cấp"
    elif available_stock <= warning_threshold:
        level = "Cao"
    elif days_remaining is not None and days_remaining <= FORECAST_DAYS_THRESHOLD:
        level = "Trung bình"
    else:
        level = "Bình thường"

    return {
        "name": pick_first(item, ["tenSanPham", "name"], "Sản phẩm"),
        "sku": pick_first(item, ["sku", "SKU", "maSKU", "maSanPhamChiTiet", "maSanPham"], "Chưa có SKU"),
        "color": pick_first(item, ["tenMauSac", "color"], ""),
        "size": pick_first(item, ["tenKichCo", "size"], ""),
        "real_stock": real_stock,
        "reserved_stock": reserved_stock,
        "available_stock": available_stock,
        "warning_threshold": warning_threshold,
        "avg_daily_sales": avg_daily_sales,
        "days_remaining": days_remaining,
        "level": level,
        "link": build_item_link(item),
    }


def build_inventory_alerts(admin_data):
    products = ensure_list(admin_data.get("products"))
    variants = ensure_list(admin_data.get("productVariants") or admin_data.get("variants"))
    inventory_items = variants or products

    if not inventory_items:
        return ""

    warnings = [classify_inventory_warning(item) for item in inventory_items]
    alert_items = [item for item in warnings if item["level"] != "Bình thường"]
    alert_items.sort(
        key=lambda item: (
            warning_priority(item["level"]),
            item["available_stock"],
            item["days_remaining"] if item["days_remaining"] is not None else 9999,
        )
    )

    lines = [
        "CẢNH BÁO TỒN KHO:",
        "- Ngưỡng cảnh báo sản phẩm chi tiết: tồn khả dụng dưới 5",
        f"- Ngưỡng cảnh báo mặc định khác: {LOW_STOCK_THRESHOLD}",
        f"- Ngưỡng dự báo số ngày còn hàng: {FORECAST_DAYS_THRESHOLD}",
    ]

    if not alert_items:
        lines.append("- Chưa có sản phẩm hoặc biến thể nào vượt ngưỡng cảnh báo.")
        return "\n".join(lines)

    lines.append(f"- Tổng số sản phẩm/biến thể cần chú ý: {len(alert_items)}")
    for item in alert_items[:10]:
        variant_suffix = []
        if item["color"]:
            variant_suffix.append(item["color"])
        if item["size"]:
            variant_suffix.append(f"Size {item['size']}")
        variant_label = f" - {' - '.join(variant_suffix)}" if variant_suffix else ""

        line = (
            f"- {item['name']}{variant_label} | SKU: {item['sku']} | "
            f"Tồn thực tế: {item['real_stock']} | Giữ chỗ: {item['reserved_stock']} | "
            f"Tồn khả dụng: {item['available_stock']} | Ngưỡng: {item['warning_threshold']} | "
            f"Mức cảnh báo: {item['level']}"
        )
        if item["days_remaining"] is not None:
            line += f" | Dự kiến còn hàng: {item['days_remaining']} ngày"
        if item["avg_daily_sales"] > 0:
            line += f" | TB bán/ngày: {item['avg_daily_sales']:.1f}"
        if item["link"]:
            line += f" | {link_text(item['link'], 'Chi tiết sản phẩm')}"
        lines.append(line)

    return "\n".join(lines)


def build_today_order_alerts(admin_data):
    orders = ensure_list(admin_data.get("orders"))
    if not orders:
        return ""

    counter_orders = [
        order for order in orders
        if pick_first(order, ["summaryType", "typeGroup"], "") == "COUNTER_PENDING"
        or (
            str(pick_first(order, ["type", "loaiHoaDon"], "")).upper() == "TAI_QUAY"
            and normalize_status(order, ["TAO_MOI"])
        )
    ]
    online_orders = [
        order for order in orders
        if pick_first(order, ["summaryType", "typeGroup"], "") == "ONLINE_INCOMPLETE"
        or (
            str(pick_first(order, ["type", "loaiHoaDon"], "")).upper() in {"TRUC_TUYEN", "GIAO_HANG", "ONLINE"}
            and not normalize_status(order, ["DA_HOAN_THANH", "DA_HUY", "COMPLETED", "CANCELLED"])
        )
    ]

    if not counter_orders and not online_orders:
        return ""

    lines = [
        "HÓA ĐƠN CẦN THEO DÕI:",
        f"- Hóa đơn tại quầy: {len(counter_orders)}",
        f"- Hóa đơn online chưa hoàn thành: {len(online_orders)}",
    ]

    for order in counter_orders[:5]:
        code = pick_first(order, ["orderCode", "maHoaDon", "id"], "Chưa có mã")
        status = enum_label(pick_first(order, ["status", "trangThai"]))
        line = f"- Tại quầy {code} | Trạng thái: {status}"
        link = build_item_link(order)
        if link:
            line += f" | {link_text(link, 'Danh sách tại quầy')}"
        lines.append(line)

    for order in online_orders[:10]:
        code = pick_first(order, ["orderCode", "maHoaDon", "id"], "Chưa có mã")
        status = enum_label(pick_first(order, ["status", "trangThai"]))
        order_type = enum_label(pick_first(order, ["type", "loaiHoaDon"], "ONLINE"))
        line = f"- Online {code} | Loại: {order_type} | Trạng thái: {status}"
        link = build_item_link(order)
        if link:
            line += f" | {link_text(link, 'Chi tiết đơn hàng')}"
        lines.append(line)

    return "\n".join(lines)


def build_shift_schedule_alerts(admin_data):
    shift_schedules = ensure_list(admin_data.get("shiftSchedules") or admin_data.get("schedules"))
    if not shift_schedules:
        return ""

    shift_issue_types = {"NO_SCHEDULE_CREATED", "NO_EMPLOYEE_ASSIGNED", "ASSIGNED_BUT_NOT_RECEIVED"}
    issue_items = [
        item for item in shift_schedules
        if normalize_status(item, shift_issue_types)
        or pick_first(item, ["issueType"], "") in shift_issue_types
    ]
    if not issue_items:
        return ""

    lines = [
        "CẢNH BÁO CA LÀM:",
        f"- Tổng ca/lịch làm cần chú ý: {len(issue_items)}",
    ]

    for item in issue_items[:10]:
        issue_type = pick_first(item, ["issueType", "status"], "")
        if issue_type == "NO_SCHEDULE_CREATED":
            reason = "Chưa tạo lịch làm việc hôm nay"
        elif issue_type == "NO_EMPLOYEE_ASSIGNED":
            reason = "Chưa add nhân viên vào ca"
        elif issue_type == "ASSIGNED_BUT_NOT_RECEIVED":
            reason = "Đã phân nhân viên nhưng chưa nhận ca"
        else:
            reason = "Cần kiểm tra phân ca"

        shift_name = pick_first(item, ["shiftName", "tenCaLam"], "Ca làm")
        date = pick_first(item, ["date", "ngayLamViec"], "")
        start_time = pick_first(item, ["startTime", "gioBatDau"], "")
        end_time = pick_first(item, ["endTime", "gioKetThuc"], "")
        employee_name = pick_first(item, ["employeeName", "tenNhanVien"], "")
        line = f"- {shift_name}"
        if date:
            line += f" | Ngày: {date}"
        if start_time or end_time:
            line += f" | Giờ: {format_time_short(start_time)} - {format_time_short(end_time)}"
        if employee_name:
            line += f" | Nhân viên: {employee_name}"
        line += f" | Lý do: {reason}"
        link = build_item_link(item)
        if link:
            line += f" | {link_text(link, 'Thiết lập lịch làm việc')}"
        lines.append(line)

    return "\n".join(lines)


def build_pending_chat_alerts(admin_data):
    chat_sessions = ensure_list(admin_data.get("chatSessions") or admin_data.get("pendingChats"))
    waiting_chats = [
        chat for chat in chat_sessions
        if normalize_status(chat, ["WAITING_AGENT", "PENDING_AGENT", "WAITING_RESPONSE"])
    ]
    if not waiting_chats:
        return ""

    lines = [
        "CHAT NHÂN VIÊN CẦN TIẾP NHẬN:",
        f"- Tổng phiên chat đang chờ nhân viên: {len(waiting_chats)}",
    ]

    for chat in waiting_chats[:10]:
        customer_name = pick_first(chat, ["customerName", "tenKhachHang", "name"], "Khách hàng")
        unread_count = int(to_number(pick_first(chat, ["unreadCount", "soTinNhanChuaDoc"], 0)))
        line = f"- {customer_name}"
        if unread_count > 0:
            line += f" | Tin chưa đọc: {unread_count}"
        link = build_item_link(chat, ADMIN_PENDING_CHAT_URL)
        if link:
            line += f" | {link_text(link, 'Tiếp nhận chat')}"
        lines.append(line)

    return "\n".join(lines)


def warning_priority(level):
    order = {"Khẩn cấp": 0, "Hết hàng": 0, "Cao": 1, "Trung bình": 2, "Bình thường": 3}
    return order.get(level, 99)


def classify_order_priority(order):
    reasons = []
    priority = "LOW"
    now = datetime.now(timezone.utc)

    deadline = pick_first(order, ["shippingDeadline", "deliveryDeadline", "dueAt", "deadlineAt"])
    hours_remaining = hours_until(deadline, now)
    is_paid = truthy(pick_first(order, ["paid", "isPaid"], False))
    is_confirmed = truthy(pick_first(order, ["confirmed", "isConfirmed"], False))
    is_packed = truthy(pick_first(order, ["packed", "isPacked"], False))
    is_express = truthy(pick_first(order, ["express", "isExpress", "hoaToc"], False))
    has_complaint = truthy(pick_first(order, ["hasComplaint", "coKhieuNai"], False))
    has_refund_request = truthy(pick_first(order, ["hasRefundRequest", "yeuCauHoanTien"], False))
    has_return_request = truthy(pick_first(order, ["hasReturnRequest", "yeuCauDoiTra"], False))
    payment_error = truthy(pick_first(order, ["paymentError", "loiThanhToan"], False))
    charged_but_unpaid = truthy(pick_first(order, ["chargedButUnpaid", "biTruTienNhungChuaThanhToan"], False))
    inventory_risk = truthy(pick_first(order, ["inventoryRisk", "sanPhamSapHet"], False))
    is_vip = truthy(pick_first(order, ["vipCustomer", "isVip", "khachVip"], False))
    total_amount = to_number(pick_first(order, ["totalAmount", "tongTien", "giaTri"], 0))
    address_changes = int(to_number(pick_first(order, ["addressChangeCount", "soLanDoiDiaChi"], 0)))

    if hours_remaining is not None and hours_remaining < 0:
        priority = "CRITICAL"
        reasons.append("Đơn đã quá hạn giao")
    elif is_express and hours_remaining is not None and hours_remaining <= URGENT_ORDER_WINDOW_HOURS:
        priority = "CRITICAL"
        reasons.append("Đơn hỏa tốc sắp hết hạn xử lý")

    if payment_error or charged_but_unpaid:
        priority = "CRITICAL"
        reasons.append("Có lỗi thanh toán hoặc trừ tiền bất thường")

    if has_complaint and priority != "CRITICAL":
        priority = "HIGH"
        reasons.append("Đơn có khiếu nại")

    if has_refund_request and priority not in {"CRITICAL", "HIGH"}:
        priority = "HIGH"
        reasons.append("Có yêu cầu hoàn tiền chưa xử lý")

    if inventory_risk and priority not in {"CRITICAL", "HIGH"}:
        priority = "HIGH"
        reasons.append("Sản phẩm trong đơn có nguy cơ hết hàng")

    if is_vip and priority not in {"CRITICAL", "HIGH"}:
        priority = "HIGH"
        reasons.append("Đơn của khách VIP")

    if total_amount >= HIGH_VALUE_ORDER_THRESHOLD and priority not in {"CRITICAL", "HIGH"}:
        priority = "HIGH"
        reasons.append("Đơn giá trị cao")

    if hours_remaining is not None and 0 <= hours_remaining <= URGENT_ORDER_WINDOW_HOURS and priority not in {"CRITICAL", "HIGH"}:
        priority = "HIGH"
        reasons.append("Đơn sắp quá hạn trong thời gian ngắn")

    if is_paid and not is_confirmed and priority == "LOW":
        priority = "MEDIUM"
        reasons.append("Đơn đã thanh toán nhưng chưa xác nhận")

    if is_paid and is_confirmed and not is_packed and priority == "LOW":
        priority = "MEDIUM"
        reasons.append("Đơn đã xác nhận nhưng chưa đóng gói")

    if has_return_request and priority == "LOW":
        priority = "MEDIUM"
        reasons.append("Có yêu cầu đổi trả")

    if address_changes >= 2 and priority == "LOW":
        priority = "MEDIUM"
        reasons.append("Địa chỉ giao hàng thay đổi nhiều lần")

    return {
        "code": pick_first(order, ["orderCode", "maDonHang", "id"], "Chưa có mã"),
        "status": enum_label(pick_first(order, ["status", "trangThai"])),
        "priority": priority,
        "reasons": reasons or ["Đơn đang xử lý theo tiến độ bình thường"],
        "deadline": deadline,
        "owner": pick_first(order, ["owner", "assignedTo", "nguoiPhuTrach"], "Chưa gán"),
        "link": build_item_link(order),
    }


def build_urgent_orders(admin_data):
    orders = ensure_list(admin_data.get("orders"))
    if not orders:
        return ""

    classified_orders = [classify_order_priority(order) for order in orders]
    prioritized_orders = [item for item in classified_orders if item["priority"] != "LOW"]
    prioritized_orders.sort(key=lambda item: order_priority(item["priority"]))

    lines = [
        "PHÂN LOẠI ĐƠN HÀNG CẦN XỬ LÝ:",
        f"- Ngưỡng đơn giá trị cao: {HIGH_VALUE_ORDER_THRESHOLD:,.0f} VNĐ",
        f"- Ngưỡng cảnh báo đơn sắp quá hạn: {URGENT_ORDER_WINDOW_HOURS:g} giờ",
    ]

    if not prioritized_orders:
        lines.append("- Chưa có đơn hàng cần ưu tiên xử lý từ dữ liệu hiện tại.")
        return "\n".join(lines)

    grouped_counts = {
        "CRITICAL": len([item for item in prioritized_orders if item["priority"] == "CRITICAL"]),
        "HIGH": len([item for item in prioritized_orders if item["priority"] == "HIGH"]),
        "MEDIUM": len([item for item in prioritized_orders if item["priority"] == "MEDIUM"]),
    }
    lines.append(
        f"- Tổng số đơn cần chú ý: {len(prioritized_orders)} "
        f"(Khẩn cấp: {grouped_counts['CRITICAL']}, Cao: {grouped_counts['HIGH']}, "
        f"Trung bình: {grouped_counts['MEDIUM']})"
    )

    for item in prioritized_orders[:10]:
        line = (
            f"- Đơn {item['code']} | Ưu tiên: {enum_label(item['priority'])} | "
            f"Trạng thái: {item['status']} | Phụ trách: {item['owner']} | "
            f"Lý do: {', '.join(item['reasons'])}"
        )
        if item["deadline"]:
            line += f" | Hạn xử lý: {format_datetime(item['deadline'])}"
        if item["link"]:
            line += f" | {link_text(item['link'], 'Chi tiết đơn hàng')}"
        lines.append(line)

    return "\n".join(lines)


def order_priority(value):
    return {"CRITICAL": 0, "HIGH": 1, "MEDIUM": 2, "LOW": 3}.get(value, 99)


def build_admin_realtime_context(admin_context="", admin_data=None):
    sections = []
    if admin_context:
        sections.append(humanize_admin_context(admin_context))

    if isinstance(admin_data, dict) and admin_data:
        sections.append(build_admin_summary(admin_data))

        order_section = build_today_order_alerts(admin_data)
        if order_section:
            sections.append(order_section)

        inventory_section = build_inventory_alerts(admin_data)
        if inventory_section:
            sections.append(inventory_section)

        urgent_orders_section = build_urgent_orders(admin_data)
        if urgent_orders_section:
            sections.append(urgent_orders_section)

        shift_section = build_shift_schedule_alerts(admin_data)
        if shift_section:
            sections.append(shift_section)

        pending_chat_section = build_pending_chat_alerts(admin_data)
        if pending_chat_section:
            sections.append(pending_chat_section)

    return "\n\n".join(section for section in sections if section).strip()


def build_admin_action_items(admin_data):
    if not isinstance(admin_data, dict):
        return []

    orders = ensure_list(admin_data.get("orders"))
    variants = ensure_list(admin_data.get("productVariants") or admin_data.get("variants"))
    products = ensure_list(admin_data.get("products"))
    inventory_items = variants or products

    low_stock_items = [
        item for item in (classify_inventory_warning(entry) for entry in inventory_items)
        if item["level"] in {"Khẩn cấp", "Hết hàng", "Cao"}
    ]
    low_stock_items.sort(
        key=lambda item: (
            warning_priority(item["level"]),
            item["available_stock"],
            item["days_remaining"] if item["days_remaining"] is not None else 9999,
        )
    )

    priority_orders = [
        item for item in (classify_order_priority(order) for order in orders)
        if item["priority"] in {"CRITICAL", "HIGH", "MEDIUM"}
    ]
    priority_orders.sort(key=lambda item: order_priority(item["priority"]))

    actions = []

    if priority_orders:
        top_order = priority_orders[0]
        action = (
            f"Ưu tiên xử lý đơn {top_order['code']} "
            f"({enum_label(top_order['priority'])}: {', '.join(top_order['reasons'])})"
        )
        if top_order["link"]:
            action += f" | {link_text(top_order['link'], 'Chi tiết đơn hàng')}"
        actions.append(action)

    if low_stock_items:
        top_stock = low_stock_items[0]
        action = (
            f"Kiểm tra tồn kho {top_stock['name']} (SKU: {top_stock['sku']}) - "
            f"tồn khả dụng còn {top_stock['available_stock']}, mức {top_stock['level']}"
        )
        if top_stock["link"]:
            action += f" | {link_text(top_stock['link'], 'Chi tiết sản phẩm')}"
        actions.append(action)

    waiting_chats = [
        chat for chat in ensure_list(admin_data.get("chatSessions") or admin_data.get("pendingChats"))
        if normalize_status(chat, ["WAITING_AGENT", "PENDING_AGENT", "WAITING_RESPONSE"])
    ]
    if waiting_chats:
        actions.append(f"Đang có {len(waiting_chats)} phiên chat chờ nhân viên tiếp nhận. | {link_text(ADMIN_PENDING_CHAT_URL, 'Tiếp nhận chat')}")

    shift_issue_types = {"NO_SCHEDULE_CREATED", "NO_EMPLOYEE_ASSIGNED", "ASSIGNED_BUT_NOT_RECEIVED"}
    shift_issues = [
        item for item in ensure_list(admin_data.get("shiftSchedules") or admin_data.get("schedules"))
        if normalize_status(item, shift_issue_types)
        or pick_first(item, ["issueType"], "") in shift_issue_types
    ]
    if shift_issues:
        top_shift = shift_issues[0]
        issue_type = pick_first(top_shift, ["issueType", "status"], "")
        if issue_type == "NO_SCHEDULE_CREATED":
            reason = "chưa tạo lịch làm việc hôm nay"
        elif issue_type == "NO_EMPLOYEE_ASSIGNED":
            reason = "chưa add nhân viên vào ca"
        else:
            reason = "chưa nhận ca"
        action = f"Kiểm tra {pick_first(top_shift, ['shiftName', 'tenCaLam'], 'ca làm')} vì {reason}"
        link = build_item_link(top_shift)
        if link:
            action += f" | {link_text(link, 'Thiết lập lịch làm việc')}"
        actions.append(action)

    return actions[:3]


def build_proactive_admin_digest(admin_context="", admin_data=None, include_auto_header=True):
    generated_at = pick_first(
        admin_data if isinstance(admin_data, dict) else {},
        ["generatedAt", "generated_at", "timestamp", "capturedAt"],
        datetime.now(VIETNAM_TZ).isoformat(),
    )

    sections = ["AI HỖ TRỢ ADMIN"]
    if include_auto_header:
        sections.extend([
            f"- Tự động nhắc: mỗi {PROACTIVE_ADMIN_INTERVAL_MINUTES} phút",
            f"- Thời điểm tổng hợp: {format_datetime(generated_at)}",
        ])

    realtime_context = build_admin_realtime_context(admin_context, admin_data)
    if realtime_context:
        sections.append(realtime_context)

    action_items = build_admin_action_items(admin_data)
    if action_items:
        sections.append("ƯU TIÊN NGAY:")
        sections.extend(f"- {item}" for item in action_items)
    else:
        sections.append("ƯU TIÊN NGAY:\n- Chưa có đầu việc khẩn cần đẩy lên từ dữ liệu hiện tại.")

    return "\n\n".join(section for section in sections if section).strip()
