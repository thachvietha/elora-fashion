import React, { useState, useEffect } from 'react';
import { StyleSheet, Text, View, Modal, TouchableOpacity, TextInput, FlatList, ActivityIndicator, Image, ScrollView } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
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
        donGiaTo: maxPrice ? Number(maxPrice) : undefined,
      });

      if (pageNum === 1) {
        setProducts(res.items);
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
    setMaxPrice('');
  };

  const formatPrice = (price: number) => {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price);
  };

  const renderFilterChips = (options: DataCombobox[], selectedValue: string | null, onSelect: (val: string | null) => void) => (
    <ScrollView horizontal showsHorizontalScrollIndicator={false} style={styles.chipScroll}>
      <TouchableOpacity 
        style={[styles.chip, !selectedValue && styles.chipSelected]}
        onPress={() => onSelect(null)}
      >
        <Text style={[styles.chipText, !selectedValue && styles.chipTextSelected]}>Tất cả</Text>
      </TouchableOpacity>
      {options.map(opt => (
        <TouchableOpacity 
          key={opt.value}
          style={[styles.chip, selectedValue === opt.value && styles.chipSelected]}
          onPress={() => onSelect(opt.value)}
        >
          <Text style={[styles.chipText, selectedValue === opt.value && styles.chipTextSelected]}>{opt.label}</Text>
        </TouchableOpacity>
      ))}
    </ScrollView>
  );

  const renderProductItem = ({ item }: { item: SanPhamChonGioHangResponse }) => (
    <View style={styles.productCard}>
      {item.duongDanAnh ? (
        <Image source={{ uri: item.duongDanAnh }} style={styles.productImage} />
      ) : (
        <View style={[styles.productImage, { backgroundColor: COLORS.border }]} />
      )}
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
              <Text style={styles.priceSale}>{formatPrice(item.giaBanSauGiam)}</Text>
              <Text style={styles.priceOriginal}>{formatPrice(item.giaBan)}</Text>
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

          <Text style={styles.filterLabel}>Màu sắc:</Text>
          {renderFilterChips(mauSacOptions, mauSacId, setMauSacId)}

          <Text style={styles.filterLabel}>Kích cỡ:</Text>
          {renderFilterChips(kichCoOptions, kichCoId, setKichCoId)}

          <View style={styles.priceFilterRow}>
            <TextInput
              style={styles.priceInput}
              placeholder="Giá từ"
              keyboardType="numeric"
              value={minPrice}
              onChangeText={setMinPrice}
            />
            <Text style={{ marginHorizontal: 8 }}>-</Text>
            <TextInput
              style={styles.priceInput}
              placeholder="Giá đến"
              keyboardType="numeric"
              value={maxPrice}
              onChangeText={setMaxPrice}
            />
          </View>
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
  chipScroll: {
    marginBottom: 8,
  },
  chip: {
    paddingHorizontal: 16,
    paddingVertical: 6,
    borderRadius: 16,
    backgroundColor: COLORS.background,
    borderWidth: 1,
    borderColor: COLORS.border,
    marginRight: 8,
  },
  chipSelected: {
    backgroundColor: COLORS.primary,
    borderColor: COLORS.primary,
  },
  chipText: {
    fontSize: 13,
    color: COLORS.text,
  },
  chipTextSelected: {
    color: COLORS.white,
    fontWeight: 'bold',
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
  productImage: {
    width: 60,
    height: 60,
    borderRadius: 6,
    marginRight: 12,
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
    marginRight: 8,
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
