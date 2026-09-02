import os

import requests


CUSTOMER_WEB_BASE_URL = os.environ.get("CUSTOMER_WEB_BASE_URL", "http://localhost:9980")
CUSTOMER_CHAT_PRODUCT_PATH_TEMPLATE = os.environ.get(
    "CUSTOMER_CHAT_PRODUCT_PATH_TEMPLATE",
    "/customer/products/{product_id}",
)
INTERNAL_PRODUCT_DETAIL_PATH_TEMPLATE = os.environ.get(
    "INTERNAL_PRODUCT_DETAIL_PATH_TEMPLATE",
    "/san-pham/{product_id}/chi-tiet",
)
CUSTOMER_PRODUCTS_LIST_URL = os.environ.get(
    "CUSTOMER_PRODUCTS_LIST_URL",
    "http://localhost:9980/san-pham/danh-sach",
)
BACKEND_URL = os.environ.get("BACKEND_URL", "http://localhost:8386")
PRODUCTS_API = f"{BACKEND_URL}/api/v1/customer/san-pham"
DISCOUNTED_PRODUCTS_API = f"{BACKEND_URL}/api/v1/customer/san-pham/giam-gia"
PRODUCT_DETAIL_API = f"{BACKEND_URL}/api/v1/customer/san-pham/{{product_id}}"
BEST_SELLING_PRODUCTS_API = f"{BACKEND_URL}/api/v1/customer/san-pham/ban-chay"
ONE_MILLION = 1_000_000
DEFAULT_PROMPT_PRODUCT_LIMIT = int(os.environ.get("DEFAULT_PROMPT_PRODUCT_LIMIT", "10"))


def to_number(value, default=0):
    if value is None:
        return default
    try:
        return float(value)
    except (TypeError, ValueError):
        return default


def format_money(value):
    return f"{to_number(value):,.0f} VNĐ"


def format_price_range(min_price, max_price):
    min_price = to_number(min_price)
    max_price = to_number(max_price, min_price)
    if min_price == max_price:
        return format_money(min_price)
    return f"{format_money(min_price)} - {format_money(max_price)}"


def build_customer_product_link(product_id):
    product_path = CUSTOMER_CHAT_PRODUCT_PATH_TEMPLATE.format(product_id=product_id)
    return f"{CUSTOMER_WEB_BASE_URL.rstrip('/')}{product_path}"


def build_internal_product_link(product_id):
    product_path = INTERNAL_PRODUCT_DETAIL_PATH_TEMPLATE.format(product_id=product_id)
    return f"{CUSTOMER_WEB_BASE_URL.rstrip('/')}{product_path}"


def build_admin_products_link():
    return CUSTOMER_PRODUCTS_LIST_URL


def extract_products(response_data):
    data = response_data.get("data", [])
    if isinstance(data, list):
        return data
    if isinstance(data, dict) and isinstance(data.get("data"), list):
        return data.get("data")
    return []


def product_has_discount(product):
    min_original_price = to_number(product.get("minGiaBan", product.get("maxGiaBan", 0)))
    max_original_price = to_number(product.get("maxGiaBan", min_original_price))
    min_sale_price = to_number(product.get("minGiaBanSauGiam", min_original_price))
    max_sale_price = to_number(product.get("maxGiaBanSauGiam", max_original_price))
    discount_percent = to_number(product.get("giaTriGiamGia", 0))

    return discount_percent > 0 and (
        min_sale_price < min_original_price or max_sale_price < max_original_price
    )


def product_identity(product):
    return product.get("id") or product.get("maSanPham") or product.get("tenSanPham")


def merge_product(existing, incoming):
    if not existing:
        return incoming
    if product_has_discount(incoming) and not product_has_discount(existing):
        return {**existing, **incoming}
    return {**incoming, **existing}


def get_featured_products():
    product_sources = [
        (DISCOUNTED_PRODUCTS_API, {"limit": 20}),
        (PRODUCTS_API, {"page": 1, "size": 30}),
        (BEST_SELLING_PRODUCTS_API, {"limit": 20}),
    ]

    merged_products = {}
    for url, params in product_sources:
        try:
            response = requests.get(url, params=params, timeout=5)
            if response.status_code == 200:
                products = extract_products(response.json())
                for product in products:
                    key = product_identity(product)
                    if key:
                        merged_products[key] = merge_product(merged_products.get(key), product)
        except Exception as exc:
            print(f"Lỗi khi lấy sản phẩm từ {url}: {exc}")
    return list(merged_products.values())


def get_affordable_variants():
    try:
        response = requests.get(
            PRODUCT_VARIANTS_API,
            params={"maxGia": ONE_MILLION, "limit": 20},
            timeout=5,
        )
        if response.status_code == 200:
            return extract_products(response.json())
    except Exception as exc:
        print(f"Lỗi khi lấy biến thể sản phẩm dưới 1 triệu: {exc}")
    return []


def get_all_variants():
    """Lấy biến thể từ endpoint chi tiết thật của từng sản phẩm.

    API customer không có endpoint ``/san-pham/chi-tiet`` tổng hợp; đường dẫn cũ
    bị Spring hiểu là mã sản phẩm ``chi-tiet`` nên AI luôn nhận danh sách rỗng.
    """
    variants = []
    for product in get_featured_products():
        product_id = product.get("id")
        if not product_id:
            continue

        try:
            response = requests.get(
                PRODUCT_DETAIL_API.format(product_id=product_id), timeout=5
            )
            if response.status_code != 200:
                continue

            detail = response.json().get("data") or {}
            for variant in detail.get("bienTheList") or []:
                variants.append(
                    {
                        **variant,
                        "sanPhamId": product_id,
                        "tenSanPham": detail.get("tenSanPham") or product.get("tenSanPham"),
                        "maSanPham": detail.get("maSanPham") or product.get("maSanPham"),
                        "duongDanAnh": (variant.get("listHinhAnh") or detail.get("listHinhAnh") or [""])[0],
                    }
                )
        except Exception as exc:
            print(f"Lỗi khi lấy biến thể sản phẩm {product_id}: {exc}")

    return variants


def build_affordable_variants_prompt():
    variants = get_affordable_variants()
    if not variants:
        return ""

    lines = [
        "Danh sách biến thể sản phẩm có giá sau giảm dưới hoặc bằng 1.000.000 VNĐ "
        "(ưu tiên dùng khi khách hỏi sản phẩm dưới 1 triệu, giá rẻ, hoặc theo khoảng giá):"
    ]
    for variant in variants[:DEFAULT_PROMPT_PRODUCT_LIMIT]:
        product_name = variant.get("tenSanPham", "Sản phẩm")
        product_code = variant.get("maSanPham", "Không có mã")
        variant_code = variant.get("maSanPhamChiTiet", "Không có mã biến thể")
        color = variant.get("tenMauSac") or "Chưa rõ màu"
        size = variant.get("tenKichCo") or "Chưa rõ size"
        quantity = int(to_number(variant.get("soLuong", 0)))
        original_price = to_number(variant.get("giaBan", 0))
        sale_price = to_number(variant.get("giaBanSauGiam", original_price))
        discount_percent = to_number(variant.get("giaTriGiamGia", 0))
        image_url = variant.get("duongDanAnh", "")
        product_id = variant.get("sanPhamId", "")
        product_link = build_customer_product_link(product_id)

        lines.append(f"- {product_name} - {color}, size {size} (Mã SP: {product_code}, Mã biến thể: {variant_code})")
        lines.append(f"  Giá gốc: {format_money(original_price)}")
        if discount_percent > 0 and sale_price < original_price:
            lines.append(f"  Ưu đãi: giảm {discount_percent:.0f}%")
            lines.append(f"  Giá sau giảm/còn lại: {format_money(sale_price)}")
        else:
            lines.append(f"  Giá bán: {format_money(sale_price)}")
        lines.append(f"  Số lượng còn lại: {quantity}")
        lines.append(f"  Hình ảnh: ![{product_name}]({image_url})")
        lines.append(f"  Link chi tiết: {product_link}")

    lines.append("")
    lines.append(
        "Lưu ý: Với câu hỏi dưới 1 triệu, hãy hiển thị các biến thể ở danh sách này thay vì chỉ hiển thị khoảng giá của sản phẩm cha. "
        "Nêu rõ màu, size, giá sau giảm/còn lại và phần trăm giảm nếu có."
    )
    return "\n".join(lines)


def build_all_variants_prompt():
    """Tạo prompt chứa toàn bộ biến thể (size + màu + giá + tồn kho) cho AI."""
    variants = get_all_variants()
    if not variants:
        return ""

    # Nhóm biến thể theo sản phẩm
    from collections import defaultdict
    grouped = defaultdict(list)
    for v in variants:
        product_name = v.get("tenSanPham", "Sản phẩm")
        product_code = v.get("maSanPham", "")
        product_id = v.get("sanPhamId", "")
        key = (product_code or product_name, product_name, product_id)
        grouped[key].append(v)

    lines = [
        "DANH SÁCH BIẾN THỂ SẢN PHẨM (size + màu cụ thể, dùng khi khách hỏi về size hoặc màu nhất định):",
        "[QUY TẮC: Nếu khách yêu cầu size/màu không có trong danh sách này, phải trả lời thật 'shop chưa có' và gợi ý biến thể khác phù hợp nhất]",
    ]

    for (product_code, product_name, product_id), vlist in grouped.items():
        product_link = build_customer_product_link(product_id) if product_id else ""
        lines.append(f"\nSản phẩm: {product_name} (Mã SP: {product_code}) - Link: {product_link}")
        lines.append("  Các biến thể hiện có:")
        for v in vlist:
            color = v.get("tenMauSac") or "Chưa rõ màu"
            size = v.get("tenKichCo") or "Chưa rõ size"
            quantity = int(to_number(v.get("soLuong", 0)))
            variant_code = v.get("maSanPhamChiTiet", "")
            original_price = to_number(v.get("giaBan", 0))
            sale_price = to_number(v.get("giaBanSauGiam", original_price))
            discount_percent = to_number(v.get("giaTriGiamGia", 0))
            stock_status = f"{quantity} cái" if quantity > 0 else "Hết hàng"
            price_str = format_money(original_price)
            if discount_percent > 0 and sale_price < original_price:
                price_str = f"{format_money(original_price)} → giảm {discount_percent:.0f}% còn {format_money(sale_price)}"
            lines.append(f"    - Mã SPCT: {variant_code} | Màu: {color} | Size: {size} | Giá: {price_str} | Tồn kho: {stock_status}")

    lines.append("")
    return "\n".join(lines)


def build_featured_products_prompt():
    products = get_featured_products()
    prompt_sections = []

    # Thêm dữ liệu toàn bộ biến thể (size + màu) để AI không bịa thông tin
    all_variants_prompt = build_all_variants_prompt()
    if all_variants_prompt:
        prompt_sections.append(all_variants_prompt)

    affordable_variants_prompt = build_affordable_variants_prompt()
    if affordable_variants_prompt:
        prompt_sections.append(affordable_variants_prompt)

    if products:
        products = sorted(products, key=lambda product: product_has_discount(product), reverse=True)
        lines = ["Danh sách một số sản phẩm hiện có tại cửa hàng (dùng để gợi ý khi khách hỏi mua, hỏi giá, số lượng, hoặc ưu đãi):"]
        for product in products[:DEFAULT_PROMPT_PRODUCT_LIMIT]:
            name = product.get("tenSanPham", "Sản phẩm")
            min_original_price = to_number(product.get("minGiaBan", product.get("maxGiaBan", 0)))
            max_original_price = to_number(product.get("maxGiaBan", min_original_price))
            min_sale_price = to_number(product.get("minGiaBanSauGiam", min_original_price))
            max_sale_price = to_number(product.get("maxGiaBanSauGiam", max_original_price))
            quantity = int(to_number(product.get("soLuong", 0)))
            discount_percent = to_number(product.get("giaTriGiamGia", 0))
            image_url = product.get("duongDanAnh", "")
            product_id = product.get("id", "")
            product_code = product.get("maSanPham", "Không có mã")
            total_sold = int(to_number(product.get("tongDaBan", 0)))
            product_link = build_customer_product_link(product_id)

            has_discount = discount_percent > 0 and (
                min_sale_price < min_original_price or max_sale_price < max_original_price
            )

            lines.append(f"- Tên: {name} (Mã SP: {product_code})")
            lines.append(f"  Giá gốc: {format_price_range(min_original_price, max_original_price)}")
            lines.append(f"  Số lượng còn lại: {quantity} | Đã bán: {total_sold}")
            if has_discount:
                lines.append(f"  Ưu đãi: Có ưu đãi - giảm {discount_percent:.0f}%")
                lines.append(f"  Giá sau giảm: {format_price_range(min_sale_price, max_sale_price)}")
            else:
                lines.append("  Ưu đãi: Không có ưu đãi")
            lines.append(f"  Hình ảnh: ![{name}]({image_url})")
            lines.append(f"  Link chi tiết: {product_link}")

        lines.append("")
        lines.append(
            "Lưu ý quan trọng cho Trợ lý AI:\n"
            "1. Khi khách hỏi TÌM SẢN PHẨM theo KHOẢNG GIÁ, KHOẢNG SỐ LƯỢNG, SẢN PHẨM CÓ ƯU ĐÃI, MÃ SẢN PHẨM, hoặc HỎI SẢN PHẨM NÀO BÁN CHẠY NHẤT: HÃY LỌC TRONG DANH SÁCH TRÊN để hiển thị các sản phẩm phù hợp nhất.\n"
            "2. Khi khách hỏi theo SIZE hoặc MÀU cụ thể: Bắt buộc kiểm tra phần DANH SÁCH BIẾN THỂ SẢN PHẨM ở trên. Nếu không có biến thể đó, phải trả lời thật là 'shop chưa có' và gợi ý các biến thể khác có thật từ dữ liệu.\n"
            "3. Nếu sản phẩm có ưu đãi, luôn hiển thị rõ phần trăm giảm và giá sau giảm/còn lại.\n"
            "4. Khi hiển thị sản phẩm, HÃY GỬI KÈM MÃ MARKDOWN HÌNH ẢNH `![Tên](Link)` và link chi tiết sản phẩm.\n"
            "5. Mặc định chỉ gợi ý khoảng 10 sản phẩm phù hợp nhất. Nếu người dùng nói muốn xem thêm hoặc muốn sản phẩm khác, hãy chọn các sản phẩm khác từ phần dữ liệu còn lại."
        )
        prompt_sections.append("\n".join(lines))

    return "\n\n".join(prompt_sections)


def build_admin_inventory_context():
    products = get_featured_products()
    if not products:
        return ""

    total_inventory = 0
    total_products = 0
    enriched_products = []

    for product in products:
        quantity = int(to_number(product.get("soLuong", 0)))
        total_inventory += quantity
        total_products += 1
        enriched_products.append(
            {
                "name": product.get("tenSanPham", "Sản phẩm"),
                "code": product.get("maSanPham", "Không có mã"),
                "quantity": quantity,
                "product_id": product.get("id", ""),
            }
        )

    enriched_products.sort(key=lambda item: item["quantity"], reverse=True)

    lines = [
        "DỮ LIỆU TỒN KHO SẢN PHẨM REALTIME:",
        f"- Tổng số sản phẩm trong danh sách hiện tại: {total_products}",
        f"- Tổng số lượng tồn cộng gộp từ danh sách sản phẩm hiện tại: {total_inventory}",
        f"- Link trang quản lý sản phẩm: {build_admin_products_link()}",
        "- Khi trả lời về từng sản phẩm, ưu tiên dẫn link chi tiết của chính sản phẩm đó. Chỉ dẫn sang trang quản lý sản phẩm khi người dùng muốn xem danh sách tổng quan.",
        "- Danh sách sản phẩm và số lượng tồn hiện tại:",
    ]

    for item in enriched_products[:DEFAULT_PROMPT_PRODUCT_LIMIT]:
        lines.append(
            f"  * {item['name']} (Mã SP: {item['code']}) - Số lượng tồn: {item['quantity']}"
        )
        if item["product_id"]:
            lines.append(f"    Link chi tiết sản phẩm: {build_internal_product_link(item['product_id'])}")

    lines.append(
        "Quy ước sử dụng dữ liệu này: chỉ dùng để trả lời các câu hỏi về số lượng tồn của sản phẩm "
        "hoặc dẫn người dùng sang trang quản lý sản phẩm để kiểm tra thêm."
    )
    return "\n".join(lines)
