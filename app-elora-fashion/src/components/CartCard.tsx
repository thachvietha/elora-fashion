import React, { useState, useEffect } from 'react';
import { StyleSheet, Text, View, Image, TouchableOpacity, Alert, ActivityIndicator } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { COLORS } from '../constants/theme';
import { 
  getSanPhamGioHang, 
  tangGiamSoLuongSanPhamGioHang, 
  xoaSanPhamGioHang,
  DanhSachSanPhamGioHangResponse 
} from '../services/api/admin/banhang';

interface CartCardProps {
  hoaDonId: string;
  refreshTrigger: number;
  onCartUpdated?: () => void;
}

export default function CartCard({ hoaDonId, refreshTrigger, onCartUpdated }: CartCardProps) {
  const [loading, setLoading] = useState(false);
  const [cartItems, setCartItems] = useState<DanhSachSanPhamGioHangResponse[]>([]);

  useEffect(() => {
    if (hoaDonId) {
      fetchCart();
    }
  }, [hoaDonId, refreshTrigger]);

  const fetchCart = async () => {
    try {
      setLoading(true);
      const res = await getSanPhamGioHang(hoaDonId, { page: 1, size: 50 });
      setCartItems(res.items);
    } catch (error) {
      console.error('Error fetching cart:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleUpdateQuantity = async (item: DanhSachSanPhamGioHangResponse, addOrSub: boolean) => {
    try {
      setLoading(true);
      await tangGiamSoLuongSanPhamGioHang({
        soLuong: 1,
        isManualEdit: false,
        addOrSub
      }, item.id);
      await fetchCart();
      if (onCartUpdated) onCartUpdated();
    } catch (error: any) {
      Alert.alert('Lỗi', error.message || 'Không thể cập nhật số lượng');
      setLoading(false);
    }
  };

  const handleDeleteItem = (id: string) => {
    Alert.alert('Xác nhận', 'Bạn muốn xoá sản phẩm này khỏi giỏ hàng?', [
      { text: 'Hủy', style: 'cancel' },
      { 
        text: 'Xoá', 
        style: 'destructive',
        onPress: async () => {
          try {
            setLoading(true);
            await xoaSanPhamGioHang([id]);
            await fetchCart();
            if (onCartUpdated) onCartUpdated();
          } catch (error: any) {
            Alert.alert('Lỗi', error.message || 'Không thể xoá sản phẩm');
            setLoading(false);
          }
        }
      }
    ]);
  };

  const formatPrice = (price: number) => {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price || 0);
  };

  if (loading && cartItems.length === 0) {
    return (
      <View style={styles.card}>
        <ActivityIndicator size="large" color={COLORS.primary} />
      </View>
    );
  }

  if (cartItems.length === 0) {
    return (
      <View style={styles.card}>
        <View style={styles.emptyContainer}>
          <Ionicons name="cart-outline" size={48} color={COLORS.textLight} />
          <Text style={styles.emptyText}>Chưa có sản phẩm nào trong giỏ hàng</Text>
        </View>
      </View>
    );
  }

  return (
    <View style={styles.container}>
      <View style={styles.header}>
        <Text style={styles.title}>Giỏ Hàng ({cartItems.length})</Text>
      </View>
      
      {cartItems.map((item, index) => (
        <View key={item.id} style={styles.cartItem}>
          <View style={styles.itemImageContainer}>
            {item.duongDanAnh ? (
              <Image source={{ uri: item.duongDanAnh }} style={styles.itemImage} />
            ) : (
              <View style={[styles.itemImage, { backgroundColor: COLORS.border }]} />
            )}
            {item.giaTriGiamGia != null && (
              <View style={styles.discountBadge}>
                <Text style={styles.discountText}>-{item.giaTriGiamGia}%</Text>
              </View>
            )}
          </View>
          
          <View style={styles.itemInfo}>
            <Text style={styles.itemName} numberOfLines={2}>{item.tenSanPham}</Text>
            <Text style={styles.itemVariant}>{item.maSanPhamChiTiet} | {item.tenMauSac} | {item.tenKichCo}</Text>
            
            <View style={styles.priceRow}>
              {item.giaTriGiamGia != null ? (
                <>
                  <Text style={styles.currentPrice}>{formatPrice(item.donGia)}</Text>
                  <Text style={styles.oldPrice}>{formatPrice(item.giaBanTruocGiam)}</Text>
                </>
              ) : (
                <Text style={styles.currentPrice}>{formatPrice(item.donGia)}</Text>
              )}
            </View>

            <View style={styles.actionsRow}>
              <View style={styles.quantityControl}>
                <TouchableOpacity 
                  style={styles.qtyBtn} 
                  onPress={() => handleUpdateQuantity(item, false)}
                  disabled={item.soLuong <= 1}
                >
                  <Ionicons name="remove" size={16} color={item.soLuong <= 1 ? COLORS.textLight : COLORS.primary} />
                </TouchableOpacity>
                <Text style={styles.qtyText}>{item.soLuong}</Text>
                <TouchableOpacity 
                  style={styles.qtyBtn} 
                  onPress={() => handleUpdateQuantity(item, true)}
                >
                  <Ionicons name="add" size={16} color={COLORS.primary} />
                </TouchableOpacity>
              </View>

              <Text style={styles.totalPrice}>{formatPrice(item.thanhTien)}</Text>
            </View>
          </View>

          <TouchableOpacity 
            style={styles.deleteBtn}
            onPress={() => handleDeleteItem(item.id)}
          >
            <Ionicons name="trash-outline" size={20} color="red" />
          </TouchableOpacity>
        </View>
      ))}
    </View>
  );
}

const styles = StyleSheet.create({
  card: {
    backgroundColor: COLORS.white,
    borderRadius: 8,
    padding: 16,
    borderWidth: 1,
    borderColor: COLORS.border,
    minHeight: 150,
    justifyContent: 'center',
    alignItems: 'center',
  },
  container: {
    backgroundColor: COLORS.white,
    borderRadius: 8,
    borderWidth: 1,
    borderColor: COLORS.border,
    overflow: 'hidden',
  },
  header: {
    padding: 12,
    borderBottomWidth: 1,
    borderBottomColor: COLORS.border,
    backgroundColor: '#f9fafb',
  },
  title: {
    fontSize: 16,
    fontWeight: 'bold',
    color: COLORS.text,
  },
  emptyContainer: {
    alignItems: 'center',
    gap: 8,
  },
  emptyText: {
    color: COLORS.textLight,
    fontSize: 14,
  },
  cartItem: {
    flexDirection: 'row',
    padding: 12,
    borderBottomWidth: 1,
    borderBottomColor: COLORS.border,
    alignItems: 'center',
  },
  itemImageContainer: {
    position: 'relative',
    marginRight: 12,
  },
  itemImage: {
    width: 70,
    height: 70,
    borderRadius: 6,
  },
  discountBadge: {
    position: 'absolute',
    top: -6,
    right: -6,
    backgroundColor: 'red',
    paddingHorizontal: 4,
    paddingVertical: 2,
    borderRadius: 4,
    zIndex: 1,
  },
  discountText: {
    color: 'white',
    fontSize: 10,
    fontWeight: 'bold',
  },
  itemInfo: {
    flex: 1,
  },
  itemName: {
    fontSize: 14,
    fontWeight: '600',
    color: COLORS.text,
    marginBottom: 4,
  },
  itemVariant: {
    fontSize: 12,
    color: COLORS.textLight,
    marginBottom: 4,
  },
  priceRow: {
    flexDirection: 'row',
    alignItems: 'center',
    marginBottom: 8,
  },
  currentPrice: {
    fontSize: 14,
    fontWeight: 'bold',
    color: 'red',
    marginRight: 8,
  },
  oldPrice: {
    fontSize: 12,
    color: COLORS.textLight,
    textDecorationLine: 'line-through',
  },
  actionsRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  quantityControl: {
    flexDirection: 'row',
    alignItems: 'center',
    borderWidth: 1,
    borderColor: COLORS.primary,
    borderRadius: 16,
    paddingHorizontal: 4,
    paddingVertical: 2,
  },
  qtyBtn: {
    padding: 4,
  },
  qtyText: {
    fontSize: 14,
    fontWeight: '600',
    color: COLORS.text,
    marginHorizontal: 12,
  },
  totalPrice: {
    fontSize: 14,
    fontWeight: 'bold',
    color: COLORS.primary,
  },
  deleteBtn: {
    padding: 8,
    marginLeft: 8,
  },
});
