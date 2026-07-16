import React, { useState, useEffect } from 'react';
import { StyleSheet, Text, View, TouchableOpacity, ScrollView, Alert, ActivityIndicator, Platform } from 'react-native';
import { Ionicons, MaterialCommunityIcons } from '@expo/vector-icons';
import { COLORS } from '../constants/theme';
import CartCard from '../components/CartCard';
import { 
  taoHoaDonCho, 
  getAllHoaDonCho, 
  xoaHoaDonCho,
  DanhSachHoaDonChoResponse,
  SanPhamChonGioHangResponse,
  themSanPhamGioHang,
  ThemSanPhamGioHangRequest
} from '../services/api/admin/banhang';
import SelectProductModal from '../components/SelectProductModal';
import Toast from '../components/Toast';
import ConfirmModal from '../components/ConfirmModal';
import VNPaySyncModal from '../components/VNPaySyncModal';
import QRScannerModal from '../components/QRScannerModal';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { VITE_BASE_URL_CLIENT_SOCKET } from '../constants/url';
import AsyncStorage from '@react-native-async-storage/async-storage';
// Cần polyfill cho TextEncoder nếu React Native chưa có
if (typeof global.TextEncoder === 'undefined') {
  global.TextEncoder = class {
    encoding = 'utf-8';
    encode(str: string): Uint8Array {
      const arr = new Uint8Array(str.length);
      for (let i = 0; i < str.length; i++) {
        arr[i] = str.charCodeAt(i);
      }
      return arr;
    }
  } as any;
  global.TextDecoder = class {
    encoding = 'utf-8';
    decode(arr: Uint8Array): string {
      return String.fromCharCode.apply(null, Array.from(arr));
    }
  } as any;
}

export default function POSScreen() {
  const [loading, setLoading] = useState(false);
  const [showProductModal, setShowProductModal] = useState(false);
  const [showQRScanner, setShowQRScanner] = useState(false);
  const [vnpaySyncConfig, setVnpaySyncConfig] = useState({
    visible: false,
    amount: 0,
    orderCode: '',
    paymentUrl: '',
    customerName: '',
    customerPhone: '',
    customerAddress: '',
    customerEmail: '',
    deliveryType: '',
    shippingFee: 0,
    discountVoucher: '',
    discountDescription: '',
    discountAmount: 0,
    totalBeforeDiscount: 0,
    totalAfterDiscount: 0
  });
  
  const [hoaDonChoList, setHoaDonChoList] = useState<DanhSachHoaDonChoResponse[]>([]);
  const [activeHoaDonId, setActiveHoaDonId] = useState<string | null>(null);
  const [stompConnected, setStompConnected] = useState(false);
  const [toastConfig, setToastConfig] = useState({ visible: false, message: '', type: 'error' as 'success' | 'error' | 'info' });
  const [confirmConfig, setConfirmConfig] = useState({ visible: false, title: '', message: '', idToDelete: '' });

  const showToast = (message: string, type: 'success' | 'error' | 'info' = 'error') => {
    setToastConfig({ visible: true, message, type });
  };

  useEffect(() => {
    fetchHoaDonCho();

    let stompClient: Client;
    const connectWebSocket = async () => {
      const token = await AsyncStorage.getItem('accessToken');
      stompClient = new Client({
        webSocketFactory: () => new SockJS(`${VITE_BASE_URL_CLIENT_SOCKET}/ws`),
        reconnectDelay: 5000,
        connectHeaders: {
          Authorization: `Bearer ${token}`
        },
        onConnect: () => {
          setStompConnected(true);
          stompClient.subscribe('/topic/ban-hang', (message) => {
            if (message.body === 'update') {
               fetchHoaDonCho();
               setCartRefreshTrigger(prev => prev + 1);
            }
          });
          stompClient.subscribe('/topic/vnpay-sync', (message) => {
            try {
              const data = JSON.parse(message.body);
              if (data.action === 'SHOW') {
                setVnpaySyncConfig({
                  visible: true,
                  amount: data.amount,
                  orderCode: data.orderCode,
                  paymentUrl: data.paymentUrl,
                  customerName: data.customerName || '',
                  customerPhone: data.customerPhone || '',
                  customerAddress: data.customerAddress || '',
                  customerEmail: data.customerEmail || '',
                  deliveryType: data.deliveryType || 'Tại quầy',
                  shippingFee: data.shippingFee || 0,
                  discountVoucher: data.discountVoucher || '',
                  discountDescription: data.discountDescription || '',
                  discountAmount: data.discountAmount || 0,
                  totalBeforeDiscount: data.totalBeforeDiscount || 0,
                  totalAfterDiscount: data.totalAfterDiscount || 0
                });
              } else if (data.action === 'CLOSE' || data.action === 'SUCCESS') {
                setVnpaySyncConfig(prev => ({ ...prev, visible: false }));
                if (data.action === 'SUCCESS') {
                  showToast('Thanh toán thành công từ Web!', 'success');
                  fetchHoaDonCho();
                }
              }
            } catch (e) {
              console.log('Parse error', e);
            }
          });
        },
        onDisconnect: () => {
          setStompConnected(false);
        },
        onWebSocketError: (error) => {
          console.error('Error with websocket', error);
          setStompConnected(false);
        },
        onStompError: (frame) => {
          console.error('Broker error: ' + frame.headers['message']);
          setStompConnected(false);
        }
      });
      stompClient.activate();
    };
    
    connectWebSocket();

    return () => {
      if (stompClient) stompClient.deactivate();
    };
  }, []);

  const fetchHoaDonCho = async () => {
    try {
      const data = await getAllHoaDonCho();
      setHoaDonChoList(data);
      if (data.length === 0) {
        setActiveHoaDonId(null);
      } else {
        setActiveHoaDonId(prev => {
          // If no invoice is selected, or the currently selected one was deleted, switch to the first one
          const isExist = data.find(hd => hd.id === prev);
          if (!prev || !isExist) {
            return data[0].id;
          }
          return prev;
        });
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
      showToast('Tạo hóa đơn thành công', 'success');
    } catch (error: any) {
      console.log('Lỗi tạo hóa đơn:', error);
      showToast(error.message || 'Không thể tạo hóa đơn chờ', 'error');
    } finally {
      setLoading(false);
    }
  };

  const [cartRefreshTrigger, setCartRefreshTrigger] = useState(0);

  const handleXoaHoaDon = (id: string) => {
    setConfirmConfig({
      visible: true,
      title: 'Xác nhận',
      message: 'Bạn có chắc chắn muốn hủy hóa đơn này?',
      idToDelete: id
    });
  };

  const executeXoaHoaDon = async (id: string) => {
    try {
      await xoaHoaDonCho(id);
      if (activeHoaDonId === id) setActiveHoaDonId(null);
      await fetchHoaDonCho();
      showToast('Hủy hóa đơn thành công', 'success');
    } catch (error: any) {
      console.log('Lỗi xóa hóa đơn:', error.message);
      showToast(error.message || 'Không thể hủy hóa đơn', 'error');
    }
  };

  const handleQRScan = async (data: string) => {
    setShowQRScanner(false);
    if (!activeHoaDonId) {
      showToast('Vui lòng chọn hóa đơn trước khi quét mã', 'error');
      return;
    }
    
    try {
      setLoading(true);
      const req: ThemSanPhamGioHangRequest = {
        sanPhamChiTietId: data,
        soLuong: 1,
        themOrQuet: false
      };
      await themSanPhamGioHang(req, activeHoaDonId);
      setCartRefreshTrigger(prev => prev + 1);
      await fetchHoaDonCho();
      showToast('Thêm sản phẩm thành công', 'success');
    } catch (error: any) {
      showToast(error.message || 'Không thể thêm sản phẩm từ mã QR', 'error');
    } finally {
      setLoading(false);
    }
  };

  const handleSelectProduct = async (product: SanPhamChonGioHangResponse) => {
    if (!activeHoaDonId) {
      showToast('Vui lòng chọn một hóa đơn trước khi thêm sản phẩm', 'error');
      return;
    }
    try {
      setLoading(true);
      const req: ThemSanPhamGioHangRequest = {
        sanPhamChiTietId: product.id,
        soLuong: 1,
        themOrQuet: true
      };
      await themSanPhamGioHang(req, activeHoaDonId);
      
      setCartRefreshTrigger(prev => prev + 1);
      await fetchHoaDonCho();
      setShowProductModal(false);
      showToast('Thêm sản phẩm thành công', 'success');
    } catch (error: any) {
      console.log('Lỗi thêm sản phẩm:', error.message);
      showToast(error.message || 'Không thể thêm sản phẩm', 'error');
    } finally {
      setLoading(false);
    }
  };

  const activeHoaDon = hoaDonChoList.find(hd => hd.id === activeHoaDonId);

  return (
    <>
      <Toast 
        visible={toastConfig.visible} 
        message={toastConfig.message} 
        type={toastConfig.type} 
        onHide={() => setToastConfig(prev => ({ ...prev, visible: false }))} 
      />
      <ConfirmModal
        visible={confirmConfig.visible}
        title={confirmConfig.title}
        message={confirmConfig.message}
        onConfirm={() => executeXoaHoaDon(confirmConfig.idToDelete)}
        onCancel={() => setConfirmConfig(prev => ({ ...prev, visible: false }))}
      />
      <VNPaySyncModal
        visible={vnpaySyncConfig.visible}
        amount={vnpaySyncConfig.amount}
        orderCode={vnpaySyncConfig.orderCode}
        paymentUrl={vnpaySyncConfig.paymentUrl}
        customerName={vnpaySyncConfig.customerName}
        customerPhone={vnpaySyncConfig.customerPhone}
        customerAddress={vnpaySyncConfig.customerAddress}
        customerEmail={vnpaySyncConfig.customerEmail}
        deliveryType={vnpaySyncConfig.deliveryType}
        shippingFee={vnpaySyncConfig.shippingFee}
        discountVoucher={vnpaySyncConfig.discountVoucher}
        discountDescription={vnpaySyncConfig.discountDescription}
        discountAmount={vnpaySyncConfig.discountAmount}
        totalBeforeDiscount={vnpaySyncConfig.totalBeforeDiscount}
        totalAfterDiscount={vnpaySyncConfig.totalAfterDiscount}
        onClose={() => setVnpaySyncConfig(prev => ({ ...prev, visible: false }))}
      />
      <View style={styles.container}>
        <View style={styles.topSection}>
          <View>
            <Text style={styles.pageTitle}>Bán hàng tại quầy</Text>
            <Text style={styles.pageSubtitle}>
              {activeHoaDon ? `Hoá đơn: ${activeHoaDon.maHoaDon}` : 'Chưa chọn hoá đơn'}
            </Text>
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
                <View style={{ flexDirection: 'row', alignItems: 'center', marginRight: 6 }}>
                  <Text style={[styles.invoiceTabText, activeHoaDonId === hd.id && styles.invoiceTabTextActive, { marginRight: 4 }]}>
                    HĐ - {hd.maHoaDon.replace('HD_', '')}
                  </Text>
                  <View style={[styles.qtyBadge, activeHoaDonId === hd.id ? styles.qtyBadgeActive : null]}>
                    <Text style={[styles.qtyBadgeText, activeHoaDonId === hd.id ? styles.qtyBadgeTextActive : null]}>
                      {hd.soLuongSanPham || 0}
                    </Text>
                  </View>
                </View>
                <TouchableOpacity onPress={() => handleXoaHoaDon(hd.id)} style={styles.closeTabBtn}>
                  <Ionicons name="close" size={16} color={activeHoaDonId === hd.id ? COLORS.white : COLORS.textLight} />
                </TouchableOpacity>
              </TouchableOpacity>
            ))}
          </ScrollView>
        </View>

        {/* Action Buttons */}
        <View style={styles.buttonGroup}>
          <TouchableOpacity 
            style={[styles.actionBtn, { backgroundColor: COLORS.primary, borderColor: COLORS.primary }]}
            onPress={() => {
              if (!activeHoaDonId) {
                showToast('Vui lòng chọn hoặc tạo hóa đơn trước', 'error');
                return;
              }
              setShowProductModal(true);
            }}
          >
            <Ionicons name="search" size={20} color={COLORS.white} />
            <Text style={[styles.actionBtnText, { color: COLORS.white }]}>Chọn sản phẩm</Text>
          </TouchableOpacity>
          <TouchableOpacity style={[styles.actionBtn, { borderColor: COLORS.primary }]} onPress={() => setShowQRScanner(true)}>
            <MaterialCommunityIcons name="barcode-scan" size={20} color={COLORS.primary} />
            <Text style={[styles.actionBtnText, { color: COLORS.primary }]}>Quét QR</Text>
          </TouchableOpacity>
        </View>

        {activeHoaDonId && (
          <CartCard 
            hoaDonId={activeHoaDonId} 
            refreshTrigger={cartRefreshTrigger} 
            onCartUpdated={() => fetchHoaDonCho()} 
            showToast={showToast}
          />
        )}
        </View>

      <SelectProductModal 
        visible={showProductModal} 
        onClose={() => setShowProductModal(false)}
        onSelectProduct={handleSelectProduct}
      />
      <QRScannerModal
        visible={showQRScanner}
        onClose={() => setShowQRScanner(false)}
        onScan={handleQRScan}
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
    fontWeight: '500',
  },
  invoiceTabTextActive: {
    color: COLORS.white,
    fontWeight: 'bold',
  },
  qtyBadge: {
    backgroundColor: COLORS.border,
    borderRadius: 10,
    paddingHorizontal: 5,
    paddingVertical: 1,
    minWidth: 18,
    alignItems: 'center',
    justifyContent: 'center',
  },
  qtyBadgeActive: {
    backgroundColor: 'rgba(255,255,255,0.2)',
  },
  qtyBadgeText: {
    fontSize: 10,
    fontWeight: 'bold',
    color: COLORS.textLight,
  },
  qtyBadgeTextActive: {
    color: COLORS.white,
  },
  closeTabBtn: {
    padding: 2,
    borderRadius: 10,
    backgroundColor: 'rgba(0,0,0,0.1)',
  },
});
