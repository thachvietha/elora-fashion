import unittest

from services.admin_service import (
    build_admin_action_items,
    build_today_order_alerts,
    build_urgent_orders,
    enum_label,
    humanize_admin_context,
)


class AdminEnumLabelTests(unittest.TestCase):
    def test_enum_label_translates_known_values_and_preserves_plain_text(self):
        self.assertEqual(enum_label("WAITING_AGENT"), "Đang chờ nhân viên tiếp nhận")
        self.assertEqual(enum_label("CHO_XAC_NHAN"), "Chờ xác nhận")
        self.assertEqual(enum_label("Nội dung có sẵn"), "Nội dung có sẵn")

    def test_admin_context_hides_duplicate_internal_enum_code(self):
        context = (
            "Hóa đơn chờ tại quầy đang mở: 3 hóa đơn. "
            "Đơn hàng online chờ xác nhận (CHO_XAC_NHAN): 2 đơn."
        )

        result = humanize_admin_context(context)

        self.assertEqual(
            result,
            "Hóa đơn chờ tại quầy đang mở: 3 hóa đơn. "
            "Đơn hàng online chờ xác nhận: 2 đơn.",
        )
        self.assertNotIn("CHO_XAC_NHAN", result)

    def test_admin_context_translates_standalone_enum_code(self):
        self.assertEqual(
            humanize_admin_context("Trạng thái: CHO_XAC_NHAN"),
            "Trạng thái: Chờ xác nhận",
        )

    def test_order_alert_does_not_expose_enum_codes(self):
        result = build_today_order_alerts(
            {
                "orders": [
                    {
                        "orderCode": "HD01",
                        "type": "TRUC_TUYEN",
                        "status": "CHO_XAC_NHAN",
                    }
                ]
            }
        )

        self.assertIn("Loại: Trực tuyến", result)
        self.assertIn("Trạng thái: Chờ xác nhận", result)
        self.assertNotIn("TRUC_TUYEN", result)
        self.assertNotIn("CHO_XAC_NHAN", result)

    def test_priority_is_displayed_in_vietnamese(self):
        admin_data = {
            "orders": [
                {
                    "orderCode": "HD02",
                    "status": "DA_XAC_NHAN",
                    "paid": True,
                    "confirmed": False,
                }
            ]
        }

        digest = build_urgent_orders(admin_data)
        actions = build_admin_action_items(admin_data)

        self.assertIn("Ưu tiên: Trung bình", digest)
        self.assertIn("Trạng thái: Đã xác nhận", digest)
        self.assertNotIn("MEDIUM", digest)
        self.assertIn("(Trung bình:", actions[0])


if __name__ == "__main__":
    unittest.main()
