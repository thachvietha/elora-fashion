import os

import requests


CUSTOMER_WEB_BASE_URL = os.environ.get("CUSTOMER_WEB_BASE_URL", "http://localhost:9980")
PRODUCTS_API = "http://localhost:8386/api/v1/customer/san-pham"
DISCOUNTED_PRODUCTS_API = "http://localhost:8386/api/v1/customer/san-pham/giam-gia"
PRODUCT_VARIANTS_API = "http://localhost:8386/api/v1/customer/san-pham/chi-tiet"
BEST_SELLING_PRODUCTS_API = "http://localhost:8386/api/v1/customer/san-pham/ban-chay"
ONE_MILLION = 1_000_000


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


def build_product_link(product_id):
    return f"{CUSTOMER_WEB_BASE_URL.rstrip('/')}/customer/products/{product_id}"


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


def build_affordable_variants_prompt():
    variants = get_affordable_variants()
    if not variants:
        return ""

    lines = [
        "Danh sách biến thể sản phẩm có giá sau giảm dưới hoặc bằng 1.000.000 VNĐ "
        "(ưu tiên dùng khi khách hỏi sản phẩm dưới 1 triệu, giá rẻ, hoặc theo khoảng giá):"
    ]
    for variant in variants[:20]:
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
        product_link = build_product_link(product_id)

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


def build_featured_products_prompt():
    products = get_featured_products()
    prompt_sections = []

    affordable_variants_prompt = build_affordable_variants_prompt()
    if affordable_variants_prompt:
        prompt_sections.append(affordable_variants_prompt)

    if products:
        products = sorted(products, key=lambda product: product_has_discount(product), reverse=True)
        lines = ["Danh sách một số sản phẩm hiện có tại cửa hàng (dùng để gợi ý khi khách hỏi mua, hỏi giá, số lượng, hoặc ưu đãi):"]
        for product in products[:30]:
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
            product_link = build_product_link(product_id)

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
            "2. Nếu sản phẩm có ưu đãi, luôn hiển thị rõ phần trăm giảm và giá sau giảm/còn lại.\n"
            "3. Khi hiển thị sản phẩm, HÃY GỬI KÈM MÃ MARKDOWN HÌNH ẢNH `![Tên](Link)` và link chi tiết sản phẩm."
        )
        prompt_sections.append("\n".join(lines))

    return "\n\n".join(prompt_sections)
