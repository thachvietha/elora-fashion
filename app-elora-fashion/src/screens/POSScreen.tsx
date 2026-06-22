import React, { useState, useEffect } from 'react';
import { StyleSheet, Text, View, TouchableOpacity, ScrollView, Alert, ActivityIndicator } from 'react-native';
import { Ionicons, MaterialCommunityIcons } from '@expo/vector-icons';
import { COLORS } from '../constants/theme';
import CartCard from '../components/CartCard';
import { 
  taoHoaDonCho, 
  getAllHoaDonCho, 
  xoaHoaDonCho,
  DanhSachHoaDonChoResponse,
  SanPhamChonGioHangResponse,
  themSanPhamGioHang
} from '../services/api/admin/banhang';
import SelectProductModal from '../components/SelectProductModal';

export default function POSScreen() {
  const [loading, setLoading] = useState(false);
  const [showProductModal, setShowProductModal] = useState(false);
  
  const [hoaDonChoList, setHoaDonChoList] = useState<DanhSachHoaDonChoResponse[]>([]);
  const [activeHoaDonId, setActiveHoaDonId] = useState<string | null>(null);

  useEffect(() => {
    fetchHoaDonCho();
  }, []);

  const fetchHoaDonCho = async () => {
    try {
      const data = await getAllHoaDonCho();
      setHoaDonChoList(data);
      if (data.length > 0 && !activeHoaDonId) {
        setActiveHoaDonId(data[0].id);
      } else if (data.length === 0) {
        setActiveHoaDonId(null);
      }
    } catch (error) {
      console.error('Error fetching invoices:', error);
    }
  };

  const handleTaoHoaDon = async () => {
    try {
      setLoading(true);
      await taoHoaDonCho();
      await fetchHoaDonCho();
    } catch (error: any) {
      Alert.alert('Lỗi', error.message || 'Không thể tạo hóa đơn chờ');
    } finally {
      setLoading(false);
    }
  };

  const [cartRefreshTrigger, setCartRefreshTrigger] = useState(0);

  const handleXoaHoaDon = (id: string) => {
    Alert.alert('Xác nhận', 'Bạn có chắc chắn muốn hủy hóa đơn này?', [
      { text: 'Hủy', style: 'cancel' },
      { 
        text: 'Đồng ý', 
        style: 'destructive',
        onPress: async () => {
          try {
            await xoaHoaDonCho(id);
            if (activeHoaDonId === id) setActiveHoaDonId(null);
            await fetchHoaDonCho();
          } catch (error: any) {
            Alert.alert('Lỗi', error.message || 'Không thể hủy hóa đơn');
          }
        }
      }
    ]);
  };

  const handleSelectProduct = async (product: SanPhamChonGioHangResponse) => {
    if (!activeHoaDonId) {
      Alert.alert('Lỗi', 'Vui lòng chọn một hóa đơn trước khi thêm sản phẩm');
      return;
    }
    try {
      setLoading(true);
      await themSanPhamGioHang({
        sanPhamChiTietId: product.id,
        soLuong: 1,
        themOrQuet: false
      }, activeHoaDonId);
      
      // Kích hoạt load lại giỏ hàng
      setCartRefreshTrigger(prev => prev + 1);
      setShowProductModal(false);
    } catch (error: any) {
      Alert.alert('Lỗi', error.message || 'Không thể thêm sản phẩm');
    } finally {
      setLoading(false);
    }
  };

  const activeHoaDon = hoaDonChoList.find(hd => hd.id === activeHoaDonId);

  return (
    <>
      <ScrollView style={styles.container} contentContainerStyle={{ paddingBottom: 100 }}>
        {/* Connection Status & Title */}
        <View style={styles.topSection}>
          <View>
            <Text style={styles.pageTitle}>Bán hàng tại quầy</Text>
            <Text style={styles.pageSubtitle}>
              {activeHoaDon ? `Hoá đơn: ${activeHoaDon.maHoaDon}` : 'Chưa chọn hoá đơn'}
            </Text>
          </View>
          <View style={styles.statusBadge}>
            <View style={[styles.statusDot, { backgroundColor: COLORS.primary }]} />
            <Text style={[styles.statusText, { color: COLORS.primary }]}>Đang kết nối...</Text>
          </View>
        </View>

        {/* Invoice Tabs */}
        <View style={styles.invoiceTabsContainer}>
          <ScrollView horizontal showsHorizontalScrollIndicator={false} contentContainerStyle={styles.invoiceTabsContent}>
            {hoaDonChoList.map(hd => (
              <TouchableOpacity 
                key={hd.id}
                style={[styles.invoiceTab, activeHoaDonId === hd.id && styles.invoiceTabActive]}
                onPress={() => setActiveHoaDonId(hd.id)}
              >
                <Text style={[styles.invoiceTabText, activeHoaDonId === hd.id && styles.invoiceTabTextActive]}>
                  HĐ - {hd.maHoaDon.replace('HD_', '')}
                </Text>
                <TouchableOpacity onPress={() => handleXoaHoaDon(hd.id)} style={styles.closeTabBtn}>
                  <Ionicons name="close" size={16} color={activeHoaDonId === hd.id ? COLORS.white : COLORS.textLight} />
                </TouchableOpacity>
              </TouchableOpacity>
            ))}
          </ScrollView>
        </View>

        {/* Plus Button */}
        <View style={styles.actionRow}>
          <TouchableOpacity 
            style={[styles.plusButton, { backgroundColor: COLORS.primary }]}
            onPress={handleTaoHoaDon}
            disabled={loading || hoaDonChoList.length >= 10}
          >
            {loading ? (
              <ActivityIndicator size="small" color={COLORS.white} />
            ) : (
              <Ionicons name="add" size={24} color={COLORS.white} />
            )}
          </TouchableOpacity>
        </View>

        {/* Action Buttons */}
        <View style={styles.buttonGroup}>
          <TouchableOpacity 
            style={[styles.actionBtn, { borderColor: COLORS.blue }]}
            onPress={() => {
              if (!activeHoaDonId) {
                Alert.alert('Lỗi', 'Vui lòng chọn hoặc tạo hóa đơn trước');
                return;
              }
              setShowProductModal(true);
            }}
          >
            <Ionicons name="search" size={20} color={COLORS.blue} />
            <Text style={[styles.actionBtnText, { color: COLORS.blue }]}>Chọn sản phẩm</Text>
          </TouchableOpacity>
          <TouchableOpacity style={[styles.actionBtn, { borderColor: COLORS.primary }]}>
            <MaterialCommunityIcons name="barcode-scan" size={20} color={COLORS.primary} />
            <Text style={[styles.actionBtnText, { color: COLORS.primary }]}>Quét SERIAL</Text>
          </TouchableOpacity>
        </View>

        {activeHoaDonId && (
          <CartCard 
            hoaDonId={activeHoaDonId} 
            refreshTrigger={cartRefreshTrigger} 
            onCartUpdated={() => fetchHoaDonCho()} // Update invoice summary (total price etc) if needed
          />
        )}
      </ScrollView>

      <SelectProductModal 
        visible={showProductModal} 
        onClose={() => setShowProductModal(false)}
        onSelectProduct={handleSelectProduct}
      />
    </>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    padding: 16,
  },
  topSection: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'flex-start',
    marginBottom: 16,
  },
  pageTitle: {
    fontSize: 18,
    fontWeight: 'bold',
    color: COLORS.text,
    marginBottom: 4,
  },
  pageSubtitle: {
    fontSize: 14,
    color: COLORS.textLight,
  },
  statusBadge: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: COLORS.border,
    paddingHorizontal: 12,
    paddingVertical: 6,
    borderRadius: 16,
  },
  statusDot: {
    width: 6,
    height: 6,
    borderRadius: 3,
    marginRight: 6,
  },
  statusText: {
    fontSize: 12,
    fontWeight: '600',
  },
  actionRow: {
    alignItems: 'flex-end',
    marginBottom: 16,
  },
  plusButton: {
    width: 40,
    height: 40,
    borderRadius: 8,
    justifyContent: 'center',
    alignItems: 'center',
  },
  buttonGroup: {
    flexDirection: 'row',
    gap: 12,
    marginBottom: 16,
  },
  actionBtn: {
    flex: 1,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    paddingVertical: 12,
    borderWidth: 1,
    borderRadius: 8,
    backgroundColor: COLORS.white,
    gap: 8,
  },
  actionBtnText: {
    fontWeight: '600',
    fontSize: 14,
  },
  invoiceTabsContainer: {
    marginBottom: 16,
  },
  invoiceTabsContent: {
    paddingRight: 16,
    gap: 8,
  },
  invoiceTab: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: COLORS.white,
    borderWidth: 1,
    borderColor: COLORS.border,
    paddingVertical: 8,
    paddingHorizontal: 12,
    borderRadius: 8,
  },
  invoiceTabActive: {
    backgroundColor: COLORS.primary,
    borderColor: COLORS.primary,
  },
  invoiceTabText: {
    fontSize: 14,
    color: COLORS.text,
    marginRight: 6,
    fontWeight: '500',
  },
  invoiceTabTextActive: {
    color: COLORS.white,
    fontWeight: 'bold',
  },
  closeTabBtn: {
    padding: 2,
    borderRadius: 10,
    backgroundColor: 'rgba(0,0,0,0.1)',
  },
});
