package udpm.hn.server.core.customer.service.impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.core.customer.dto.request.SearchSanPhamFilterRequest;
import udpm.hn.server.core.customer.dto.response.CustomerFilterOptionsResponse;
import udpm.hn.server.core.customer.dto.response.CustomerSanPhamDetailResponse;
import udpm.hn.server.core.customer.dto.response.DotGiamGiaHomepageResponse;
import udpm.hn.server.core.customer.repository.CustomerSanPhamRepository;
import udpm.hn.server.core.customer.service.CustomerSanPhamService;
import udpm.hn.server.entity.SanPham;
import udpm.hn.server.repository.*;
import udpm.hn.server.utils.Helper;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomerSanPhamServiceImpl implements CustomerSanPhamService {

  CustomerSanPhamRepository customerSanPhamRepository;
  MauSacRepository mauSacRepository;
  KichCoRepository kichCoRepository;
  ThuongHieuRepository thuongHieuRepository;
  ChatLieuRepository chatLieuRepository;
  CoAoRepository coAoRepository;
  OngTayAoRepository ongTayAoRepository;
  KieuDangRepository kieuDangRepository;

  @Override
  public ResponseObject<?> getAllSanPham(SearchSanPhamFilterRequest request) {
    if (request.getPage() <= 0) {
      request.setPage(1);
    }
    Pageable pageable = Helper.createPageable(request, "ngay_tao");
    return new ResponseObject<>(
        PageableObject.of(
            customerSanPhamRepository.searchSanPhamOnline(
                pageable, request, request.getMinGia(), request.getMaxGia())),
        HttpStatus.OK,
        "Lấy danh sách sản phẩm thành công");
  }

  @Override
  public ResponseObject<?> getFilterOptions() {
    CustomerFilterOptionsResponse response = new CustomerFilterOptionsResponse();

    response.setThuongHieu(
        thuongHieuRepository.findAll().stream()
            .map(
                th ->
                    new CustomerFilterOptionsResponse.AttributeOption(
                        th.getId(), th.getMaThuongHieu(), th.getTenThuongHieu()))
            .collect(Collectors.toList()));

    response.setKichCo(
        kichCoRepository.findAll().stream()
            .map(
                kc ->
                    new CustomerFilterOptionsResponse.AttributeOption(
                        kc.getId(), kc.getMaKichCo(), kc.getTenKichCo()))
            .collect(Collectors.toList()));

    response.setMauSac(
        mauSacRepository.findAll().stream()
            .map(
                ms ->
                    new CustomerFilterOptionsResponse.AttributeOption(
                        ms.getId(), ms.getMaMauSac(), ms.getTenMauSac(), ms.getMaMauHex()))
            .collect(Collectors.toList()));

    response.setChatLieu(
        chatLieuRepository.findAll().stream()
            .map(
                cl ->
                    new CustomerFilterOptionsResponse.AttributeOption(
                        cl.getId(), cl.getMaChatLieu(), cl.getTenChatLieu()))
            .collect(Collectors.toList()));

    response.setCoAo(
        coAoRepository.findAll().stream()
            .map(
                ca ->
                    new CustomerFilterOptionsResponse.AttributeOption(
                        ca.getId(), ca.getMaCoAo(), ca.getTenCoAo()))
            .collect(Collectors.toList()));

    response.setTayAo(
        ongTayAoRepository.findAll().stream()
            .map(
                ta ->
                    new CustomerFilterOptionsResponse.AttributeOption(
                        ta.getId(), ta.getMaTayAo(), ta.getTenTayAo()))
            .collect(Collectors.toList()));

    response.setKieuDang(
        kieuDangRepository.findAll().stream()
            .map(
                kd ->
                    new CustomerFilterOptionsResponse.AttributeOption(
                        kd.getId(), kd.getMaKieuDang(), kd.getTenKieuDang()))
            .collect(Collectors.toList()));

    return new ResponseObject<>(
        response, HttpStatus.OK, "Lấy danh sách thuộc tính bộ lọc thành công");
  }

  @Override
  public ResponseObject<?> getSanPhamDetail(String id) {
    SanPham sanPham =
        customerSanPhamRepository
            .findById(id)
            .orElseThrow(
                () -> new IllegalArgumentException("Không tìm thấy sản phẩm với id: " + id));

    CustomerSanPhamDetailResponse response = new CustomerSanPhamDetailResponse();
    response.setId(sanPham.getId());
    response.setMaSanPham(sanPham.getMaSanPham());
    response.setTenSanPham(sanPham.getTenSanPham());
    response.setMoTa(sanPham.getMoTa());
    response.setTrangThai(sanPham.getTrangThai() != null ? sanPham.getTrangThai().ordinal() : null);

    if (sanPham.getThuongHieu() != null) {
      response.setTenThuongHieu(sanPham.getThuongHieu().getTenThuongHieu());
    }
    if (sanPham.getXuatXu() != null) {
      response.setTenXuatXu(sanPham.getXuatXu().getTenXuatXu());
    }
    if (sanPham.getChatLieu() != null) {
      response.setTenChatLieu(sanPham.getChatLieu().getTenChatLieu());
    }
    if (sanPham.getCoAo() != null) {
      response.setTenCoAo(sanPham.getCoAo().getTenCoAo());
    }
    if (sanPham.getOngTayAo() != null) {
      response.setTenTayAo(sanPham.getOngTayAo().getTenTayAo());
    }

    // Fetch variants
    Map<String, List<String>> anhTheoBienThe =
        customerSanPhamRepository.getImagesBySanPhamIdGroupedByVariant(id).stream()
            .collect(
                Collectors.groupingBy(
                    row -> (String) row[0],
                    Collectors.mapping(row -> (String) row[1], Collectors.toList())));

    response.setBienTheList(
        customerSanPhamRepository.getChiTietVariantsBySanPhamId(id).stream()
            .map(
                variant -> {
                  CustomerSanPhamDetailResponse.SanPhamChiTietDto dto =
                      new CustomerSanPhamDetailResponse.SanPhamChiTietDto();
                  dto.setId(variant.getId());
                  dto.setMaSanPhamChiTiet(variant.getMaSanPhamChiTiet());
                  dto.setSoLuong(variant.getSoLuong());
                  dto.setGiaBan(variant.getGiaBan());
                  dto.setGiaBanSauGiam(variant.getGiaBanSauGiam());
                  dto.setMauSacId(variant.getMauSacId());
                  dto.setTenMauSac(variant.getTenMauSac());
                  dto.setMaMauHex(variant.getMaMauHex());
                  dto.setKichCoId(variant.getKichCoId());
                  dto.setTenKichCo(variant.getTenKichCo());
                  dto.setListHinhAnh(
                      anhTheoBienThe.getOrDefault(variant.getId(), List.of()));
                  return dto;
                })
            .collect(Collectors.toList()));

    // Fetch images
    response.setListHinhAnh(customerSanPhamRepository.getImagesBySanPhamId(id));

    return new ResponseObject<>(response, HttpStatus.OK, "Lấy chi tiết sản phẩm thành công");
  }

  @Override
  public ResponseObject<?> getSanPhamBanChay(int limit) {
    int safeLimit = (limit > 0 && limit <= 20) ? limit : 8;
    return new ResponseObject<>(
        customerSanPhamRepository.getSanPhamBanChay(safeLimit),
        HttpStatus.OK,
        "Lấy danh sách sản phẩm bán chạy thành công");
  }

  @Override
  public ResponseObject<?> getSanPhamDangGiamGia(int limit) {
    int safeLimit = (limit > 0 && limit <= 30) ? limit : 20;
    return new ResponseObject<>(
        customerSanPhamRepository.getSanPhamDangGiamGia(safeLimit),
        HttpStatus.OK,
        "Lấy danh sách sản phẩm đang giảm giá thành công");
  }

  @Override
  public ResponseObject<?> getSanPhamChiTietTheoGia(
      BigDecimal minGia, BigDecimal maxGia, int limit) {
    int safeLimit = (limit > 0 && limit <= 50) ? limit : 20;
    return new ResponseObject<>(
        customerSanPhamRepository.getSanPhamChiTietTheoGia(minGia, maxGia, safeLimit),
        HttpStatus.OK,
        "Lấy danh sách biến thể sản phẩm theo giá thành công");
  }

  @Override
  public ResponseObject<?> getActiveDotGiamGia() {
    List<DotGiamGiaHomepageResponse> result =
        customerSanPhamRepository.getActiveDotGiamGia().stream()
            .map(
                p ->
                    new DotGiamGiaHomepageResponse(
                        p.getId(),
                        p.getMaDotGiamGia(),
                        p.getTenDotGiamGia(),
                        p.getGiaTriGiamGia(),
                        p.getNgayBatDau(),
                        p.getNgayKetThuc(),
                        p.getMoTa(),
                        p.getSoLuongSanPham(),
                        p.getDuongDanAnh()))
            .collect(Collectors.toList());

    return new ResponseObject<>(result, HttpStatus.OK, "Lấy danh sách đợt giảm giá thành công");
  }
}
