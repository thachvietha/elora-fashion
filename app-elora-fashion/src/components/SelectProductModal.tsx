import React, { useState, useEffect } from 'react';
import { StyleSheet, Text, View, Modal, TouchableOpacity, TextInput, FlatList, ActivityIndicator, Image, ScrollView, Platform } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import Slider from '@react-native-community/slider';
import { COLORS } from '../constants/theme';
import { getSanPhamChonGioHang, SanPhamChonGioHangResponse } from '../services/api/admin/banhang';
import { getAllMauSacCombobox, getAllKichCoCombobox } from '../services/api/admin/hoadon';
import { DataCombobox } from '../typings/api/api.common';

interface SelectProductModalProps {
  visible: boolean;
  onClose: () => void;
  onSelectProduct: (product: SanPhamChonGioHangResponse) => void;
}

export default function SelectProductModal({ visible, onClose, onSelectProduct }: SelectProductModalProps) {
  const [loading, setLoading] = useState(false);
  const [products, setProducts] = useState<SanPhamChonGioHangResponse[]>([]);
  const [mauSacOptions, setMauSacOptions] = useState<DataCombobox[]>([]);
  const [kichCoOptions, setKichCoOptions] = useState<DataCombobox[]>([]);

  // Filter state
  const [tenOrMa, setTenOrMa] = useState('');
  const [mauSacId, setMauSacId] = useState<string | null>(null);
  const [kichCoId, setKichCoId] = useState<string | null>(null);
  const [minPrice, setMinPrice] = useState('');
  const [maxPrice, setMaxPrice] = useState('');
  const [globalMaxPrice, setGlobalMaxPrice] = useState<number | null>(null);

  // Pagination
  const [page, setPage] = useState(1);
  const [totalItems, setTotalItems] = useState(0);

  useEffect(() => {
    if (visible) {
      fetchOptions();
      fetchProducts(1);
    }
  }, [visible]);

  useEffect(() => {
    if (visible) {
      const timer = setTimeout(() => {
        fetchProducts(1);
      }, 500);
      return () => clearTimeout(timer);
    }
  }, [tenOrMa, mauSacId, kichCoId, minPrice, maxPrice]);

  const fetchOptions = async () => {
    try {
      const colors = await getAllMauSacCombobox();
      const sizes = await getAllKichCoCombobox();
      setMauSacOptions(colors);
      setKichCoOptions(sizes);
    } catch (error) {
      console.error('Error fetching options:', error);
    }
  };

  const fetchProducts = async (pageNum: number) => {
    try {
      setLoading(true);
      const res = await getSanPhamChonGioHang({
        page: pageNum,
        size: 10,
        tenOrMa: tenOrMa || undefined,
        mauSacId: mauSacId || undefined,
        kichCoId: kichCoId || undefined,
        donGiaForm: minPrice ? Number(minPrice) : undefined,
        // Chỉ gửi donGiaTo nếu maxPrice khác globalMaxPrice (nghĩa là user có kéo thanh trượt)
        donGiaTo: (maxPrice && maxPrice !== globalMaxPrice?.toString()) ? Number(maxPrice) : undefined,
      });

      if (pageNum === 1) {
        setProducts(res.items);
        // Tìm giá cao nhất trong mảng trả về
        if (!globalMaxPrice && res.items && res.items.length > 0) {
          const maxVal = Math.max(...res.items.map((i: any) => i.maxGiaBan || i.giaBan || 0));
          if (maxVal > 0) {
            setGlobalMaxPrice(maxVal);
            if (!maxPrice) setMaxPrice(maxVal.toString());
          }
        }
      } else {
        setProducts(prev => [...prev, ...res.items]);
      }
      setTotalItems(res.totalItems);
      setPage(pageNum);
    } catch (error) {
      console.error('Error fetching products:', error);
    } finally {
      setLoading(false);
    }
  };

  const resetFilters = () => {
    setTenOrMa('');
    setMauSacId(null);
    setKichCoId(null);
    setMinPrice('');
    if (globalMaxPrice) setMaxPrice(globalMaxPrice.toString());
    else setMaxPrice('');
    
    // Đảm bảo reload nếu các state trên đang trùng với giá trị reset
    // (vì useEffect chỉ chạy khi state THAY ĐỔI)
    setTimeout(() => {
      fetchProducts(1);
    }, 50);
  };

  const formatPrice = (price: any) => {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(Number(price) || 0);
  };

  const CustomDropdown = ({ options, value, onChange, placeholder, zIndex }: any) => {
    const [isOpen, setIsOpen] = useState(false);
    const selectedOpt = options.find((o: any) => o.value === value);
    return (
      <View style={{ position: 'relative', zIndex, marginBottom: 8 }}>
        <TouchableOpacity 
          style={styles.dropdownBtn} 
          onPress={() => setIsOpen(!isOpen)}
        >
          <Text style={styles.dropdownBtnText}>{selectedOpt ? selectedOpt.label : placeholder}</Text>
          <Ionicons name={isOpen ? "chevron-up" : "chevron-down"} size={20} color={COLORS.textLight} />
        </TouchableOpacity>
        {isOpen && (
          <View style={styles.dropdownList}>
            <ScrollView style={{ maxHeight: 150 }} nestedScrollEnabled>
              <TouchableOpacity style={styles.dropdownItem} onPress={() => {onChange(null); setIsOpen(false)}}>
                <Text style={[styles.dropdownItemText, !value && styles.dropdownItemTextActive]}>Tất cả</Text>
              </TouchableOpacity>
              {options.map((opt: any) => (
                <TouchableOpacity key={opt.value} style={styles.dropdownItem} onPress={() => {onChange(opt.value); setIsOpen(false)}}>
                  <Text style={[styles.dropdownItemText, value === opt.value && styles.dropdownItemTextActive]}>{opt.label}</Text>
                </TouchableOpacity>
              ))}
            </ScrollView>
          </View>
        )}
      </View>
    );
  };

  const renderProductItem = ({ item }: { item: SanPhamChonGioHangResponse }) => (
    <View style={styles.productCard}>
      <View style={styles.itemImageContainer}>
        {item.duongDanAnh ? (
          <Image source={{ uri: item.duongDanAnh }} style={styles.productImage} />
        ) : (
          <View style={[styles.productImage, { backgroundColor: COLORS.border }]} />
        )}
        {item.giaTriGiamGia ? (
          <View style={styles.discountBadge}>
            <Text style={styles.discountText}>-{item.giaTriGiamGia}%</Text>
          </View>
        ) : null}
      </View>
      <View style={styles.productInfo}>
        <Text style={styles.productName} numberOfLines={2}>{item.tenSanPham}</Text>
        <Text style={styles.productSku}>{item.maSanPhamChiTiet}</Text>
        <View style={styles.productDetailsRow}>
          <Text style={styles.productAttr}>Màu: {item.tenMauSac}</Text>
          <Text style={styles.productAttr}>Size: {item.tenKichCo}</Text>
        </View>
        <Text style={styles.productStock}>Tồn: {item.soLuong}</Text>
        <View style={styles.priceRow}>
          {item.giaBanSauGiam ? (
            <>
              <Text style={styles.priceOriginal}>{formatPrice(item.giaBan)}</Text>
              <Text style={styles.priceSale}>{formatPrice(item.giaBanSauGiam)}</Text>
            </>
          ) : (
            <Text style={styles.priceNormal}>{formatPrice(item.giaBan || 0)}</Text>
          )}
        </View>
      </View>
      <TouchableOpacity 
        style={styles.selectButton}
        onPress={() => onSelectProduct(item)}
      >
        <Text style={styles.selectButtonText}>Chọn</Text>
      </TouchableOpacity>
    </View>
  );

  return (
    <Modal
      visible={visible}
      animationType="slide"
      presentationStyle="pageSheet"
      onRequestClose={onClose}
    >
      <View style={styles.container}>
        {/* Header */}
        <View style={styles.header}>
          <Text style={styles.headerTitle}>Chọn sản phẩm</Text>
          <TouchableOpacity onPress={onClose} style={styles.closeBtn}>
            <Ionicons name="close" size={24} color={COLORS.text} />
          </TouchableOpacity>
        </View>

        {/* Filters */}
        <View style={styles.filtersContainer}>
          <View style={styles.searchRow}>
            <View style={styles.searchInputContainer}>
              <Ionicons name="search" size={20} color={COLORS.textLight} />
              <TextInput
                style={styles.searchInput}
                placeholder="Nhập tên hoặc mã sản phẩm..."
                value={tenOrMa}
                onChangeText={setTenOrMa}
              />
            </View>
            <TouchableOpacity style={styles.resetBtn} onPress={resetFilters}>
              <Ionicons name="refresh" size={20} color={COLORS.white} />
            </TouchableOpacity>
          </View>

          <View style={{ flexDirection: 'row', gap: 12, zIndex: 10 }}>
            <View style={{ flex: 1, zIndex: 10 }}>
              <Text style={styles.filterLabel}>Màu sắc:</Text>
              <CustomDropdown options={mauSacOptions} value={mauSacId} onChange={setMauSacId} placeholder="Tất cả" zIndex={10} />
            </View>
            <View style={{ flex: 1, zIndex: 9 }}>
              <Text style={styles.filterLabel}>Kích cỡ:</Text>
              <CustomDropdown options={kichCoOptions} value={kichCoId} onChange={setKichCoId} placeholder="Tất cả" zIndex={9} />
            </View>
          </View>

          <Text style={styles.filterLabel}>Khoảng giá (Dưới {formatPrice(Number(maxPrice) || globalMaxPrice || 5000000)}):</Text>
          {Platform.OS === 'web' ? (
            <View style={{ marginTop: 8 }}>
              <input 
                type="range" min="0" max={globalMaxPrice || 5000000} step="50000" 
                value={maxPrice || globalMaxPrice || 5000000} 
                onChange={(e: any) => setMaxPrice(e.target.value)} 
                style={{ width: '100%', cursor: 'pointer', accentColor: COLORS.primary }}
              />
            </View>
          ) : (
            <View style={{ marginTop: 8, paddingHorizontal: 4 }}>
              <Slider
                style={{ width: '100%', height: 40 }}
                minimumValue={0}
                maximumValue={globalMaxPrice || 5000000}
                step={50000}
                value={Number(maxPrice) || globalMaxPrice || 5000000}
                onValueChange={(val) => setMaxPrice(val.toString())}
                minimumTrackTintColor={COLORS.primary}
                maximumTrackTintColor={COLORS.border}
                thumbTintColor={COLORS.primary}
              />
            </View>
          )}
        </View>

        {/* Product List */}
        <View style={styles.listContainer}>
          <Text style={styles.totalItemsText}>Tổng {totalItems} sản phẩm</Text>
          <FlatList
            data={products}
            keyExtractor={(item) => item.maSanPhamChiTiet}
            renderItem={renderProductItem}
            contentContainerStyle={styles.flatListContent}
            onEndReached={() => {
              if (products.length < totalItems) {
                fetchProducts(page + 1);
              }
            }}
            onEndReachedThreshold={0.5}
            ListFooterComponent={loading ? <ActivityIndicator size="large" color={COLORS.primary} style={{ margin: 16 }} /> : null}
          />
        </View>
      </View>
    </Modal>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: COLORS.background,
  },
  header: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    paddingVertical: 16,
    borderBottomWidth: 1,
    borderBottomColor: COLORS.border,
    backgroundColor: COLORS.white,
  },
  headerTitle: {
    fontSize: 18,
    fontWeight: 'bold',
    color: COLORS.text,
  },
  closeBtn: {
    position: 'absolute',
    right: 16,
    padding: 4,
  },
  filtersContainer: {
    backgroundColor: COLORS.white,
    padding: 16,
    borderBottomWidth: 1,
    borderBottomColor: COLORS.border,
    zIndex: 10,
    elevation: 10,
  },
  searchRow: {
    flexDirection: 'row',
    alignItems: 'center',
    marginBottom: 12,
  },
  searchInputContainer: {
    flex: 1,
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: COLORS.background,
    borderWidth: 1,
    borderColor: COLORS.border,
    borderRadius: 8,
    paddingHorizontal: 12,
    marginRight: 8,
  },
  searchInput: {
    flex: 1,
    paddingVertical: 10,
    paddingHorizontal: 8,
    fontSize: 14,
  },
  resetBtn: {
    backgroundColor: COLORS.primary,
    width: 44,
    height: 44,
    borderRadius: 8,
    justifyContent: 'center',
    alignItems: 'center',
  },
  filterLabel: {
    fontSize: 13,
    fontWeight: '600',
    color: COLORS.text,
    marginBottom: 6,
    marginTop: 4,
  },
  dropdownBtn: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    backgroundColor: COLORS.background,
    borderWidth: 1,
    borderColor: COLORS.border,
    borderRadius: 8,
    paddingHorizontal: 12,
    paddingVertical: 10,
  },
  dropdownBtnText: {
    fontSize: 14,
    color: COLORS.text,
  },
  dropdownList: {
    position: 'absolute',
    top: '100%',
    left: 0,
    right: 0,
    backgroundColor: COLORS.white,
    borderWidth: 1,
    borderColor: COLORS.border,
    borderRadius: 8,
    marginTop: 4,
    elevation: 3,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
  },
  dropdownItem: {
    paddingHorizontal: 12,
    paddingVertical: 10,
    borderBottomWidth: 1,
    borderBottomColor: COLORS.background,
  },
  dropdownItemText: {
    fontSize: 14,
    color: COLORS.text,
  },
  dropdownItemTextActive: {
    color: COLORS.primary,
    fontWeight: 'bold',
  },
  sliderLabel: {
    fontSize: 12,
    color: COLORS.textSecondary,
    marginBottom: 4,
  },
  priceFilterRow: {
    flexDirection: 'row',
    alignItems: 'center',
    marginTop: 8,
  },
  priceInput: {
    flex: 1,
    borderWidth: 1,
    borderColor: COLORS.border,
    borderRadius: 8,
    paddingVertical: 8,
    paddingHorizontal: 12,
    fontSize: 14,
    backgroundColor: COLORS.background,
  },
  listContainer: {
    flex: 1,
    backgroundColor: COLORS.background,
    zIndex: 1,
    elevation: 1,
  },
  totalItemsText: {
    fontSize: 13,
    color: COLORS.textLight,
    paddingHorizontal: 16,
    paddingVertical: 12,
  },
  flatListContent: {
    paddingHorizontal: 16,
    paddingBottom: 24,
  },
  productCard: {
    flexDirection: 'row',
    backgroundColor: COLORS.white,
    borderRadius: 8,
    padding: 12,
    marginBottom: 12,
    borderWidth: 1,
    borderColor: COLORS.border,
    alignItems: 'center',
  },
  itemImageContainer: {
    position: 'relative',
    marginRight: 12,
  },
  productImage: {
    width: 60,
    height: 60,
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
  productInfo: {
    flex: 1,
    justifyContent: 'center',
  },
  productName: {
    fontSize: 14,
    fontWeight: '600',
    color: COLORS.text,
    marginBottom: 2,
  },
  productSku: {
    fontSize: 12,
    color: COLORS.textLight,
    marginBottom: 4,
  },
  productDetailsRow: {
    flexDirection: 'row',
    gap: 12,
    marginBottom: 2,
  },
  productAttr: {
    fontSize: 12,
    color: COLORS.text,
  },
  productStock: {
    fontSize: 12,
    color: COLORS.blue,
    marginBottom: 4,
  },
  priceRow: {
    flexDirection: 'row',
    alignItems: 'center',
  },
  priceNormal: {
    fontSize: 14,
    fontWeight: 'bold',
    color: COLORS.primary,
  },
  priceSale: {
    fontSize: 14,
    fontWeight: 'bold',
    color: 'red',
    marginLeft: 8,
  },
  priceOriginal: {
    fontSize: 12,
    color: COLORS.textLight,
    textDecorationLine: 'line-through',
  },
  selectButton: {
    backgroundColor: COLORS.primary,
    paddingHorizontal: 16,
    paddingVertical: 8,
    borderRadius: 6,
    marginLeft: 8,
  },
  selectButtonText: {
    color: COLORS.white,
    fontWeight: '600',
    fontSize: 13,
  },
});
