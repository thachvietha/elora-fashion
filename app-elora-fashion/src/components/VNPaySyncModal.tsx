import React, { useState, useEffect } from 'react';
import { StyleSheet, View, Text, Modal, TouchableOpacity, Image, ActivityIndicator, ScrollView } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { COLORS } from '../constants/theme';

interface VNPaySyncModalProps {
  visible: boolean;
  amount: number;
  orderCode: string;
  paymentUrl: string;
  customerName?: string;
  customerPhone?: string;
  customerAddress?: string;
  customerEmail?: string;
  deliveryType?: string;
  shippingFee?: number;
  discountVoucher?: string;
  discountDescription?: string;
  discountAmount?: number;
  totalBeforeDiscount?: number;
  totalAfterDiscount?: number;
  onClose: () => void;
}

export default function VNPaySyncModal({ 
  visible, amount, orderCode, paymentUrl, 
  customerName, customerPhone, customerAddress, customerEmail,
  deliveryType, shippingFee, discountVoucher, discountDescription, discountAmount, 
  totalBeforeDiscount, totalAfterDiscount,
  onClose 
}: VNPaySyncModalProps) {
  const [timeLeft, setTimeLeft] = useState(300);

  useEffect(() => {
    let timer: NodeJS.Timeout;
    if (visible && paymentUrl) {
      setTimeLeft(300);
      timer = setInterval(() => {
        setTimeLeft((prev) => {
          if (prev <= 1) {
            clearInterval(timer);
            onClose();
            return 0;
          }
          return prev - 1;
        });
      }, 1000);
    }
    return () => {
      if (timer) clearInterval(timer);
    };
  }, [visible, paymentUrl]);

  const formattedTime = `${Math.floor(timeLeft / 60)}:${(timeLeft % 60).toString().padStart(2, '0')}`;
  
  const formatMoney = (val: number) => {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val || 0);
  };

  if (!visible) return null;

  const isDelivery = deliveryType === 'Giao hàng';
  const hasCustomerInfo = Boolean((customerName && customerName !== 'Khách vãng lai') || customerPhone || customerEmail);

  return (
    <Modal visible={visible} transparent animationType="fade">
      <View style={styles.overlay}>
        <View style={styles.modalContainer}>
          
          <TouchableOpacity style={styles.closeBtn} onPress={onClose}>
            <Ionicons name="close" size={24} color="#9ca3af" />
          </TouchableOpacity>

          <View style={styles.header}>
            <View style={styles.iconContainer}>
              <Ionicons name="information-circle-outline" size={20} color={COLORS.white} />
            </View>
            <Text style={styles.headerTitle}>Thanh toán đơn hàng</Text>
          </View>
          
          <ScrollView style={styles.scrollView} showsVerticalScrollIndicator={false}>
            {/* Invoice Info */}
            <View style={styles.section}>
              <View style={styles.row}>
                <Text style={styles.label}>Mã đơn:</Text>
                <Text style={styles.valueBold}>{orderCode}</Text>
              </View>
              <View style={styles.row}>
                <Text style={styles.label}>Loại đơn:</Text>
                <Text style={styles.value}>{deliveryType || 'Tại quầy'}</Text>
              </View>
            </View>
            
            <View style={styles.divider} />

            {/* Customer Info & Delivery */}
            {(hasCustomerInfo || isDelivery) && (
              <View style={styles.section}>
                <Text style={styles.sectionTitle}>Thông tin người nhận</Text>
                {!!customerName && customerName !== 'Khách vãng lai' && (
                  <View style={styles.row}>
                    <Text style={styles.label}>Họ tên:</Text>
                    <Text style={styles.value}>{customerName}</Text>
                  </View>
                )}
                {!!customerPhone && (
                  <View style={styles.row}>
                    <Text style={styles.label}>SĐT:</Text>
                    <Text style={styles.value}>{customerPhone}</Text>
                  </View>
                )}
                {!!customerEmail && (
                  <View style={styles.row}>
                    <Text style={styles.label}>Email:</Text>
                    <Text style={styles.value}>{customerEmail}</Text>
                  </View>
                )}
                {isDelivery && (
                  <View style={styles.row}>
                    <Text style={styles.label}>Địa chỉ:</Text>
                    <Text style={[styles.value, { flex: 1, textAlign: 'right', marginLeft: 16 }]} numberOfLines={3}>
                      {customerAddress || 'Chưa cập nhật'}
                    </Text>
                  </View>
                )}
              </View>
            )}

            {(hasCustomerInfo || isDelivery) && <View style={styles.divider} />}

            {/* Payment Summary */}
            <View style={styles.section}>
              <Text style={styles.sectionTitle}>Chi tiết thanh toán</Text>
              <View style={styles.row}>
                <Text style={styles.label}>Tiền hàng:</Text>
                <Text style={styles.value}>{formatMoney(totalBeforeDiscount || 0)}</Text>
              </View>
              {isDelivery && (
                <View style={styles.row}>
                  <Text style={styles.label}>Phí vận chuyển:</Text>
                  <Text style={styles.value}>{shippingFee ? formatMoney(shippingFee) : 'Miễn phí'}</Text>
                </View>
              )}
              {!!discountAmount && discountAmount > 0 && (
                <View style={styles.row}>
                  <View style={{ flex: 1, paddingRight: 8 }}>
                    <Text style={styles.label}>Giảm giá {discountDescription ? discountDescription.split(' - ')[0] : ''} {discountVoucher ? `(${discountVoucher})` : ''}:</Text>
                    {!!discountDescription && discountDescription.includes(' - ') && (
                      <Text style={styles.discountDescText}>Đối tượng áp dụng: {discountDescription.split(' - ')[1]}</Text>
                    )}
                  </View>
                  <Text style={[styles.value, styles.discountText]}>- {formatMoney(discountAmount)}</Text>
                </View>
              )}
              <View style={[styles.row, { marginTop: 8 }]}>
                <Text style={[styles.label, styles.totalLabel]}>Cần thanh toán:</Text>
                <Text style={styles.amountText}>{formatMoney(amount)}</Text>
              </View>
            </View>

            {/* QR Code */}
            <View style={styles.qrSection}>
              <View style={styles.qrContainer}>
                {paymentUrl ? (
                  <Image 
                    source={{ uri: `https://api.qrserver.com/v1/create-qr-code/?size=300x300&data=${encodeURIComponent(paymentUrl)}` }} 
                    style={styles.qrImage} 
                    resizeMode="contain"
                  />
                ) : (
                  <ActivityIndicator size="large" color={COLORS.primary} style={{ margin: 40 }} />
                )}
                <Text style={styles.qrInstruction}>Mở ứng dụng Ngân hàng để quét mã QR</Text>
              </View>

              <View style={styles.timerContainer}>
                <Ionicons name="time-outline" size={18} color="#d97706" />
                <Text style={styles.timerText}>
                  Mã hết hạn sau: <Text style={styles.timerHighlight}>{formattedTime}</Text>
                </Text>
              </View>
            </View>

          </ScrollView>

        </View>
      </View>
    </Modal>
  );
}

const styles = StyleSheet.create({
  overlay: {
    flex: 1,
    backgroundColor: 'rgba(0,0,0,0.5)',
    justifyContent: 'center',
    alignItems: 'center',
  },
  modalContainer: {
    width: '90%',
    maxWidth: 450,
    maxHeight: '90%',
    backgroundColor: COLORS.white,
    borderRadius: 16,
    position: 'relative',
    elevation: 5,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.25,
    shadowRadius: 4,
    overflow: 'hidden',
  },
  closeBtn: {
    position: 'absolute',
    top: 16,
    right: 16,
    zIndex: 10,
    padding: 4,
  },
  header: {
    flexDirection: 'row',
    alignItems: 'center',
    padding: 20,
    paddingBottom: 16,
    borderBottomWidth: 1,
    borderBottomColor: '#f3f4f6',
  },
  iconContainer: {
    width: 32,
    height: 32,
    borderRadius: 16,
    backgroundColor: COLORS.primary,
    justifyContent: 'center',
    alignItems: 'center',
    marginRight: 12,
  },
  headerTitle: {
    fontSize: 18,
    fontWeight: 'bold',
    color: '#111827',
  },
  scrollView: {
    padding: 20,
  },
  section: {
    marginBottom: 16,
  },
  sectionTitle: {
    fontSize: 15,
    fontWeight: 'bold',
    color: '#374151',
    marginBottom: 12,
  },
  row: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'flex-start',
    marginBottom: 8,
  },
  label: {
    fontSize: 14,
    color: '#6b7280',
  },
  value: {
    fontSize: 14,
    color: '#111827',
    fontWeight: '500',
  },
  valueBold: {
    fontSize: 14,
    color: '#111827',
    fontWeight: 'bold',
  },
  discountText: {
    color: '#ef4444',
  },
  discountDescText: {
    fontSize: 12,
    color: '#d97706',
    marginTop: 2,
    fontStyle: 'italic',
  },
  totalLabel: {
    fontSize: 16,
    fontWeight: 'bold',
    color: '#111827',
    alignSelf: 'center',
  },
  amountText: {
    fontSize: 22,
    fontWeight: 'bold',
    color: COLORS.primary,
  },
  divider: {
    height: 1,
    backgroundColor: '#f3f4f6',
    marginVertical: 12,
  },
  qrSection: {
    alignItems: 'center',
    marginTop: 8,
    marginBottom: 20,
  },
  qrContainer: {
    width: '100%',
    backgroundColor: '#f9fafb',
    borderRadius: 16,
    padding: 16,
    alignItems: 'center',
    borderWidth: 1,
    borderColor: '#f3f4f6',
  },
  qrImage: {
    width: 220,
    height: 220,
    marginBottom: 16,
  },
  qrInstruction: {
    fontSize: 13,
    color: '#6b7280',
    fontWeight: '500',
    marginTop: 8,
  },
  timerContainer: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: '#fefdf0',
    borderColor: '#fde68a',
    borderWidth: 1,
    borderRadius: 8,
    paddingVertical: 10,
    paddingHorizontal: 16,
    marginTop: 16,
    width: '100%',
  },
  timerText: {
    marginLeft: 8,
    color: '#d97706',
    fontSize: 14,
    fontWeight: '500',
  },
  timerHighlight: {
    fontWeight: 'bold',
    color: '#b45309',
  },
});
