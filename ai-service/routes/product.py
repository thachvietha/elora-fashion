from flask import Blueprint, jsonify

from services.product_service import get_featured_products


product_bp = Blueprint("product", __name__)


@product_bp.route("/api/products/featured", methods=["GET"])
def featured_products():
    return jsonify({"data": get_featured_products()}), 200
