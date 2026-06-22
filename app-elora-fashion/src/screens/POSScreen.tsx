import { StyleSheet, Text, View, TouchableOpacity, ScrollView } from 'react-native';
import { Ionicons, MaterialCommunityIcons } from '@expo/vector-icons';
import { COLORS } from '../constants/theme';
import CartCard from '../components/CartCard';

export default function POSScreen() {
  return (
    <ScrollView style={styles.container} contentContainerStyle={{ paddingBottom: 100 }}>
      {/* Connection Status & Title */}
      <View style={styles.topSection}>
        <View>
          <Text style={styles.pageTitle}>Bán hàng tại quầy</Text>
          <Text style={styles.pageSubtitle}>Chưa chọn hoá đơn</Text>
        </View>
        <View style={styles.statusBadge}>
          <View style={[styles.statusDot, { backgroundColor: COLORS.primary }]} />
          <Text style={[styles.statusText, { color: COLORS.primary }]}>Đang kết nối...</Text>
        </View>
      </View>

      {/* Plus Button */}
      <View style={styles.actionRow}>
        <TouchableOpacity style={[styles.plusButton, { backgroundColor: COLORS.primary }]}>
          <Ionicons name="add" size={24} color={COLORS.white} />
        </TouchableOpacity>
      </View>

      {/* Action Buttons */}
      <View style={styles.buttonGroup}>
        <TouchableOpacity style={[styles.actionBtn, { borderColor: COLORS.blue }]}>
          <Ionicons name="search" size={20} color={COLORS.blue} />
          <Text style={[styles.actionBtnText, { color: COLORS.blue }]}>Chọn sản phẩm</Text>
        </TouchableOpacity>
        <TouchableOpacity style={[styles.actionBtn, { borderColor: COLORS.primary }]}>
          <MaterialCommunityIcons name="barcode-scan" size={20} color={COLORS.primary} />
          <Text style={[styles.actionBtnText, { color: COLORS.primary }]}>Quét SERIAL</Text>
        </TouchableOpacity>
      </View>

      <CartCard />
    </ScrollView>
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
});
