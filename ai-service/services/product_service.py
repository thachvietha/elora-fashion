import requests


FEATURED_PRODUCTS_API = "http://localhost:8386/api/v1/customer/san-pham/ban-chay?limit=30"


def get_featured_products():
    try:
        response = requests.get(FEATURED_PRODUCTS_API, timeout=5)
        if response.status_code == 200:
            return response.json().get("data", [])
    except Exception as exc:
        print(f"Lỗi khi lấy sản phẩm: {exc}")
    return []


def build_featured_products_prompt():
    products = get_featured_products()
    if not products:
        return ""

    lines = ["Danh sách một số sản phẩm hiện có tại cửa hàng (dùng để gợi ý khi khách hỏi mua, hỏi giá, số lượng, hoặc ưu đãi):"]
    for product in products[:30]:
        name = product.get("tenSanPham", "Sản phẩm")
        original_price = product.get("maxGiaBan", 0)
        sale_price = product.get("maxGiaBanSauGiam", original_price)
        quantity = product.get("soLuong", 0)
        discount_value = product.get("giaTriGiamGia", 0)
        image_url = product.get("duongDanAnh", "")
        product_id = product.get("id", "")
        product_code = product.get("maSanPham", "Không có mã")
        total_sold = product.get("tongDaBan", 0)
        product_link = f"/customer/products/{product_id}"

        has_discount = "Có ưu đãi" if discount_value and discount_value > 0 or sale_price < original_price else "Không có ưu đãi"
        
        lines.append(f"- Tên: {name} (Mã SP: {product_code})")
        lines.append(f"  Giá gốc: {original_price:,.0f} VNĐ, Giá sau giảm: {sale_price:,.0f} VNĐ")
        lines.append(f"  Số lượng còn lại: {quantity} | Đã bán: {total_sold}")
        if discount_value and discount_value > 0:
            lines.append(f"  Ưu đãi: {has_discount} (Giảm {discount_value:,.0f} VNĐ)")
        else:
            lines.append(f"  Ưu đãi: {has_discount}")
        lines.append(f"  Hình ảnh: ![{name}]({image_url})")
        lines.append(f"  Link chi tiết: {product_link}")

    lines.append("")
    lines.append(
        "Lưu ý quan trọng cho Trợ lý AI:\n"
        "1. Khi khách hỏi TÌM SẢN PHẨM theo KHOẢNG GIÁ, KHOẢNG SỐ LƯỢNG, SẢN PHẨM CÓ ƯU ĐÃI, MÃ SẢN PHẨM, hoặc HỎI SẢN PHẨM NÀO BÁN CHẠY NHẤT: HÃY LỌC TRONG DANH SÁCH TRÊN để hiển thị các sản phẩm phù hợp nhất.\n"
        "2. Khi hiển thị sản phẩm, HÃY GỬI KÈM MÃ MARKDOWN HÌNH ẢNH `![Tên](Link)` và link chi tiết sản phẩm."
    )
    return "\n".join(lines)
