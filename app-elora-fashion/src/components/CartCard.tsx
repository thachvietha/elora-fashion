import React, { useState, useEffect } from 'react';
import { StyleSheet, Text, View, Image, TouchableOpacity, Alert, ActivityIndicator, ScrollView, Platform } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { COLORS } from '../constants/theme';
import { 
  getSanPhamGioHang, 
  tangGiamSoLuongSanPhamGioHang, 
  xoaSanPhamGioHang,
  DanhSachSanPhamGioHangResponse,
  TangGiamSoLuongSanPhamGioHangRequest
} from '../services/api/admin/banhang';
import ConfirmModal from './ConfirmModal';
import { TextInput } from 'react-native';

interface CartCardProps {
  hoaDonId: string;
  refreshTrigger: number;
  onCartUpdated?: () => void;
  showToast?: (message: string, type?: 'success' | 'error' | 'info') => void;
}

export default function CartCard({ hoaDonId, refreshTrigger, onCartUpdated, showToast }: CartCardProps) {
  const [loading, setLoading] = useState(false);
  const [cartItems, setCartItems] = useState<DanhSachSanPhamGioHangResponse[]>([]);
  const [selectedItems, setSelectedItems] = useState<string[]>([]);
  const [confirmConfig, setConfirmConfig] = useState<{
    visible: boolean;
    title: string;
    message: string;
    onConfirm: () => void;
  }>({
    visible: false,
    title: '',
    message: '',
    onConfirm: () => {}
  });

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
      // Giữ lại những item đã được tick (nếu còn tồn tại)
      setSelectedItems(prev => prev.filter(id => res.items.some(item => item.id === id)));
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
      if (showToast) showToast(error.message || 'Không thể cập nhật số lượng', 'error');
      else Alert.alert('Lỗi', error.message || 'Không thể cập nhật số lượng');
      await fetchCart();
      setLoading(false);
    }
  };

  const handleManualQuantityChange = async (item: DanhSachSanPhamGioHangResponse, newQuantity: string) => {
    const parsedQty = parseInt(newQuantity.replace(/[^0-9]/g, ''), 10);
    if (isNaN(parsedQty) || parsedQty <= 0) return; // ignore invalid input while typing

    try {
      setLoading(true);
      await tangGiamSoLuongSanPhamGioHang({
        soLuong: parsedQty,
        isManualEdit: true,
        addOrSub: true // backend ignores this when isManualEdit = true
      }, item.id);
      await fetchCart();
      if (onCartUpdated) onCartUpdated();
    } catch (error: any) {
      if (showToast) showToast(error.message || 'Không thể cập nhật số lượng', 'error');
      else Alert.alert('Lỗi', error.message || 'Không thể cập nhật số lượng');
      await fetchCart();
      setLoading(false);
    }
  };

  const handleDeleteSelected = () => {
    if (selectedItems.length === 0) return;
    const doDelete = async () => {
      try {
        setLoading(true);
        await xoaSanPhamGioHang(selectedItems);
        setSelectedItems([]);
        await fetchCart();
        if (onCartUpdated) onCartUpdated();
        if (showToast) showToast('Xoá sản phẩm thành công', 'success');
      } catch (error: any) {
        if (showToast) showToast(error.message || 'Không thể xoá sản phẩm', 'error');
        else Alert.alert('Lỗi', error.message || 'Không thể xoá sản phẩm');
        setLoading(false);
      }
    };

    setConfirmConfig({
      visible: true,
      title: 'Xác nhận',
      message: 'Bạn muốn xoá các sản phẩm đã chọn khỏi giỏ hàng?',
      onConfirm: doDelete
    });
  };

  const handleDeleteItem = (id: string) => {
    const doDelete = async () => {
      try {
        setLoading(true);
        await xoaSanPhamGioHang([id]);
        await fetchCart();
        if (onCartUpdated) onCartUpdated();
        if (showToast) showToast('Xoá sản phẩm thành công', 'success');
      } catch (error: any) {
        if (showToast) showToast(error.message || 'Không thể xoá sản phẩm', 'error');
        else Alert.alert('Lỗi', error.message || 'Không thể xoá sản phẩm');
        setLoading(false);
      }
    };

    setConfirmConfig({
      visible: true,
      title: 'Xác nhận',
      message: 'Bạn muốn xoá sản phẩm này khỏi giỏ hàng?',
      onConfirm: doDelete
    });
  };

  const toggleSelect = (id: string) => {
    setSelectedItems(prev => prev.includes(id) ? prev.filter(item => item !== id) : [...prev, id]);
  };

  const toggleSelectAll = () => {
    if (selectedItems.length === cartItems.length) {
      setSelectedItems([]);
    } else {
      setSelectedItems(cartItems.map(i => i.id));
    }
  };

  const calculateTotal = () => {
    return cartItems.reduce((total, item) => total + item.thanhTien, 0);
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
      <ConfirmModal
        visible={confirmConfig.visible}
        title={confirmConfig.title}
        message={confirmConfig.message}
        onConfirm={confirmConfig.onConfirm}
        onCancel={() => setConfirmConfig(prev => ({ ...prev, visible: false }))}
      />
      <View style={styles.header}>
        <View style={{ flexDirection: 'row', alignItems: 'center' }}>
          <TouchableOpacity onPress={toggleSelectAll} style={styles.checkbox}>
            <Ionicons name={selectedItems.length === cartItems.length && cartItems.length > 0 ? "checkbox" : "square-outline"} size={22} color={COLORS.primary} />
          </TouchableOpacity>
          <Text style={styles.title}>Giỏ Hàng ({cartItems.length})</Text>
        </View>
        {selectedItems.length > 0 && (
          <TouchableOpacity onPress={handleDeleteSelected} style={styles.deleteSelectedBtn}>
            <Ionicons name="trash-outline" size={18} color={COLORS.white} />
            <Text style={styles.deleteSelectedText}>Xóa ({selectedItems.length})</Text>
          </TouchableOpacity>
        )}
      </View>
      
      <ScrollView style={styles.scrollList} contentContainerStyle={{ paddingBottom: 20 }}>
        {cartItems.map((item, index) => (
          <View key={item.id} style={styles.cartItem}>
            <TouchableOpacity onPress={() => toggleSelect(item.id)} style={styles.checkbox}>
              <Ionicons name={selectedItems.includes(item.id) ? "checkbox" : "square-outline"} size={22} color={COLORS.primary} />
            </TouchableOpacity>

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
                  <TextInput 
                    style={[styles.qtyInput, Platform.OS === 'web' && { outlineStyle: 'none' } as any]} 
                    keyboardType="numeric"
                    underlineColorAndroid="transparent"
                    value={item.soLuong.toString()}
                    onChangeText={(val) => {
                      // Cập nhật state nội bộ tạm thời để UX mượt
                      setCartItems(prev => prev.map(p => p.id === item.id ? { ...p, soLuong: val as any } : p));
                    }}
                    onBlur={(e) => handleManualQuantityChange(item, item.soLuong.toString())}
                    onSubmitEditing={(e) => handleManualQuantityChange(item, e.nativeEvent.text)}
                  />
                  <TouchableOpacity 
                    style={styles.qtyBtn} 
                    onPress={() => handleUpdateQuantity(item, true)}
                  >
                    <Ionicons name="add" size={16} color={COLORS.primary} />
                  </TouchableOpacity>
                </View>

                <Text style={styles.totalPriceItem}>{formatPrice(item.thanhTien)}</Text>
              </View>
            </View>

            <TouchableOpacity 
              style={styles.deleteBtn}
              onPress={() => handleDeleteItem(item.id)}
            >
              <Ionicons name="trash-outline" size={20} color={COLORS.primary} />
            </TouchableOpacity>
          </View>
        ))}
      </ScrollView>

      {/* Tổng thanh toán Footer */}
      <View style={styles.footer}>
        <Text style={styles.footerLabel}>Tổng thanh toán:</Text>
        <Text style={styles.footerTotal}>{formatPrice(calculateTotal())}</Text>
      </View>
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
    flex: 1, // Để chiếm nốt phần còn lại của màn hình
    backgroundColor: COLORS.white,
    borderRadius: 8,
    borderWidth: 1,
    borderColor: COLORS.border,
    overflow: 'hidden',
  },
  scrollList: {
    flex: 1,
  },
  header: {
    padding: 12,
    borderBottomWidth: 1,
    borderBottomColor: COLORS.border,
    backgroundColor: '#f9fafb',
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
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
  qtyInput: {
    fontSize: 14,
    fontWeight: '600',
    color: COLORS.text,
    width: 30,
    textAlign: 'center',
    padding: 0,
    marginHorizontal: 4,
  },
  totalPriceItem: {
    fontSize: 14,
    fontWeight: 'bold',
    color: COLORS.primary,
  },
  deleteBtn: {
    padding: 8,
    marginLeft: 8,
  },
  checkbox: {
    padding: 4,
    marginRight: 8,
  },
  deleteSelectedBtn: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: COLORS.primary,
    paddingHorizontal: 12,
    paddingVertical: 6,
    borderRadius: 6,
    gap: 4,
  },
  deleteSelectedText: {
    color: COLORS.white,
    fontSize: 12,
    fontWeight: 'bold',
  },
  footer: {
    padding: 16,
    borderTopWidth: 1,
    borderTopColor: COLORS.border,
    backgroundColor: '#fff',
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  footerLabel: {
    fontSize: 16,
    fontWeight: '600',
    color: COLORS.text,
  },
  footerTotal: {
    fontSize: 18,
    fontWeight: 'bold',
    color: 'red',
  },
});
