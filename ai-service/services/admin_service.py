import os
from datetime import datetime, timezone


LOW_STOCK_THRESHOLD = int(os.environ.get("LOW_STOCK_THRESHOLD", "10"))
FORECAST_DAYS_THRESHOLD = int(os.environ.get("FORECAST_DAYS_THRESHOLD", "7"))
URGENT_ORDER_WINDOW_HOURS = float(os.environ.get("URGENT_ORDER_WINDOW_HOURS", "2"))
HIGH_VALUE_ORDER_THRESHOLD = float(os.environ.get("HIGH_VALUE_ORDER_THRESHOLD", "5000000"))
PROACTIVE_ADMIN_INTERVAL_MINUTES = int(os.environ.get("PROACTIVE_ADMIN_INTERVAL_MINUTES", "30"))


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
        return parsed.replace(tzinfo=timezone.utc)
    return parsed


def format_datetime(value):
    parsed = parse_datetime(value) if isinstance(value, str) else value
    if not parsed:
        return "Chưa rõ thời gian"
    return parsed.astimezone().strftime("%d/%m/%Y %H:%M")


def hours_until(value, now=None):
    parsed = parse_datetime(value)
    if not parsed:
        return None
    reference = now or datetime.now(timezone.utc)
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


def build_admin_summary(admin_data):
    generated_at = pick_first(
        admin_data,
        ["generatedAt", "generated_at", "timestamp", "capturedAt"],
        datetime.now().astimezone().isoformat(),
    )
    links = admin_data.get("links") if isinstance(admin_data.get("links"), dict) else {}

    orders = ensure_list(admin_data.get("orders"))
    chat_sessions = ensure_list(admin_data.get("chatSessions") or admin_data.get("pendingChats"))
    refund_requests = ensure_list(admin_data.get("refundRequests"))
    return_requests = ensure_list(admin_data.get("returnRequests"))
    complaints = ensure_list(admin_data.get("complaints"))
    internal_tasks = ensure_list(admin_data.get("internalTasks") or admin_data.get("tasks"))

    new_orders = [order for order in orders if normalize_status(order, ["NEW", "PENDING_CONFIRMATION", "UNCONFIRMED"])]
    paid_unpacked_orders = [
        order
        for order in orders
        if truthy(pick_first(order, ["paid", "isPaid"], False))
        and not truthy(pick_first(order, ["packed", "isPacked"], False))
    ]
    due_today_orders = [
        order
        for order in orders
        if is_due_today(pick_first(order, ["shippingDeadline", "deliveryDeadline", "dueAt", "deadlineAt"]))
    ]
    overdue_orders = [
        order
        for order in orders
        if is_overdue(pick_first(order, ["shippingDeadline", "deliveryDeadline", "dueAt", "deadlineAt"]))
    ]
    waiting_chats = [
        chat for chat in chat_sessions if normalize_status(chat, ["WAITING_AGENT", "PENDING_AGENT", "WAITING_RESPONSE"])
    ]
    open_refunds = [item for item in refund_requests if not normalize_status(item, ["DONE", "RESOLVED", "CLOSED"])]
    open_returns = [item for item in return_requests if not normalize_status(item, ["DONE", "RESOLVED", "CLOSED"])]
    open_complaints = [item for item in complaints if not normalize_status(item, ["DONE", "RESOLVED", "CLOSED"])]
    due_internal_tasks = [
        task for task in internal_tasks if is_due_today(pick_first(task, ["dueAt", "deadlineAt", "dueDate"]))
    ]

    summary_items = [
        ("Đơn hàng mới cần xác nhận", len(new_orders), links.get("newOrders") or links.get("orders")),
        ("Đơn đã thanh toán nhưng chưa đóng gói", len(paid_unpacked_orders), links.get("paidUnpackedOrders") or links.get("orders")),
        ("Đơn sắp tới hạn hoặc tới hạn trong hôm nay", len(due_today_orders), links.get("dueTodayOrders") or links.get("orders")),
        ("Đơn đã quá hạn giao", len(overdue_orders), links.get("overdueOrders") or links.get("orders")),
        ("Yêu cầu hoàn tiền chưa xử lý", len(open_refunds), links.get("refundRequests")),
        ("Yêu cầu đổi trả chưa xử lý", len(open_returns), links.get("returnRequests")),
        ("Khiếu nại chưa xử lý", len(open_complaints), links.get("complaints")),
        ("Phiên chat đang chờ nhân viên", len(waiting_chats), links.get("pendingChats") or links.get("chatSessions")),
        ("Công việc nội bộ đến hạn trong ngày", len(due_internal_tasks), links.get("tasks") or links.get("internalTasks")),
    ]

    lines = [
        "TỔNG HỢP ĐẦU VIỆC TRONG NGÀY:",
        f"- Thời điểm tổng hợp: {format_datetime(generated_at)}",
    ]

    has_data = False
    for label, count, link in summary_items:
        if count <= 0:
            continue
        has_data = True
        line = f"- {label}: {count}"
        if link:
            line += f" | Link: {link}"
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
        f"- Ngưỡng cảnh báo mặc định: {LOW_STOCK_THRESHOLD}",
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
            line += f" | Link: {item['link']}"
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
        "status": pick_first(order, ["status", "trangThai"], "Chưa rõ"),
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
        f"(CRITICAL: {grouped_counts['CRITICAL']}, HIGH: {grouped_counts['HIGH']}, MEDIUM: {grouped_counts['MEDIUM']})"
    )

    for item in prioritized_orders[:10]:
        line = (
            f"- Đơn {item['code']} | Ưu tiên: {item['priority']} | "
            f"Trạng thái: {item['status']} | Phụ trách: {item['owner']} | "
            f"Lý do: {', '.join(item['reasons'])}"
        )
        if item["deadline"]:
            line += f" | Hạn xử lý: {format_datetime(item['deadline'])}"
        if item["link"]:
            line += f" | Link: {item['link']}"
        lines.append(line)

    return "\n".join(lines)


def order_priority(value):
    return {"CRITICAL": 0, "HIGH": 1, "MEDIUM": 2, "LOW": 3}.get(value, 99)


def build_admin_realtime_context(admin_context="", admin_data=None):
    sections = []
    if admin_context:
        sections.append(admin_context.strip())

    if isinstance(admin_data, dict) and admin_data:
        sections.append(build_admin_summary(admin_data))

        inventory_section = build_inventory_alerts(admin_data)
        if inventory_section:
            sections.append(inventory_section)

        urgent_orders_section = build_urgent_orders(admin_data)
        if urgent_orders_section:
            sections.append(urgent_orders_section)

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
            f"({top_order['priority']}: {', '.join(top_order['reasons'])})"
        )
        if top_order["link"]:
            action += f" | Link: {top_order['link']}"
        actions.append(action)

    if low_stock_items:
        top_stock = low_stock_items[0]
        action = (
            f"Kiểm tra tồn kho {top_stock['name']} (SKU: {top_stock['sku']}) - "
            f"tồn khả dụng còn {top_stock['available_stock']}, mức {top_stock['level']}"
        )
        if top_stock["link"]:
            action += f" | Link: {top_stock['link']}"
        actions.append(action)

    waiting_chats = [
        chat for chat in ensure_list(admin_data.get("chatSessions") or admin_data.get("pendingChats"))
        if normalize_status(chat, ["WAITING_AGENT", "PENDING_AGENT", "WAITING_RESPONSE"])
    ]
    if waiting_chats:
        actions.append(f"Đang có {len(waiting_chats)} phiên chat chờ nhân viên phản hồi.")

    return actions[:3]


def build_proactive_admin_digest(admin_context="", admin_data=None):
    generated_at = pick_first(
        admin_data if isinstance(admin_data, dict) else {},
        ["generatedAt", "generated_at", "timestamp", "capturedAt"],
        datetime.now().astimezone().isoformat(),
    )

    sections = [
        "AI HỖ TRỢ ADMIN",
        f"- Tự động nhắc: mỗi {PROACTIVE_ADMIN_INTERVAL_MINUTES} phút",
        f"- Thời điểm tổng hợp: {format_datetime(generated_at)}",
    ]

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
