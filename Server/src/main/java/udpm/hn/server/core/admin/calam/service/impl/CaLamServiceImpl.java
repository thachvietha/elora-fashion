package udpm.hn.server.core.admin.calam.service.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import udpm.hn.server.core.admin.calam.dto.request.AddAndUpdateCaLamRequest;
import udpm.hn.server.core.admin.calam.dto.request.SearchCaLamRequest;
import udpm.hn.server.core.admin.calam.repository.ADCaLamRepository;
import udpm.hn.server.core.admin.calam.service.CaLamService;
import udpm.hn.server.core.common.base.PageableObject;
import udpm.hn.server.core.common.base.ResponseObject;
import udpm.hn.server.entity.CaLam;
import udpm.hn.server.infrastructure.constant.EntityStatus;
import udpm.hn.server.utils.Helper;

import java.util.Optional;

@RequiredArgsConstructor
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CaLamServiceImpl implements CaLamService {
    ADCaLamRepository adCaLamRepository;

    @Override
    public ResponseObject<?> getAllCaLam(SearchCaLamRequest request) {
        if (request.getPage() <= 0) {
            request.setPage(1);
        }

        Pageable pageable = Helper.createPageable(request, "ngay_tao");

        return new ResponseObject<>(
                PageableObject.of(adCaLamRepository.getAllCaLam(request, pageable)),
                HttpStatus.OK,
                "Lấy danh sách ca làm thành công");
    }

    @Override
    public ResponseObject<?> addCaLam(AddAndUpdateCaLamRequest request) {
        if (adCaLamRepository.existsByTenCaLamIgnoreCase(Helper.normalizeSpace(request.getTenCaLam()))) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Tên ca làm đã tồn tại ");

        }
        if(adCaLamRepository.existsByMaMauIgnoreCase(request.getMaMau())){
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Mã màu đã tồn tại");
        }
        if (adCaLamRepository.existsByThoiGianBatDauAndThoiGianKetThuc(request.getThoiGianBatDau(), request.getThoiGianKetThuc())) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Khoảng  thời gian đã tồn tại ");
        }
        if (adCaLamRepository.isOverlappingCaLamForCreate(request.getThoiGianBatDau(),request.getThoiGianKetThuc())) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Khoảng  thời gian đã tồn tại ");
        }
        CaLam caLam = new CaLam();
        caLam.setTenCaLam(request.getTenCaLam());
        caLam.setThoiGianBatDau(request.getThoiGianBatDau());
        caLam.setThoiGianKetThuc(request.getThoiGianKetThuc());
        caLam.setMaMau(request.getMaMau());
        adCaLamRepository.save(caLam);
        return new ResponseObject<>(null, HttpStatus.CREATED, "Tạo ca làm thành công");
    }

    @Override
    public ResponseObject<?> updateCaLam(AddAndUpdateCaLamRequest request, String id) {
        Optional<CaLam>caLamOptional = adCaLamRepository.findById(id);
        if (!caLamOptional.isPresent()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Ca làm không tồn tại");

        }
        CaLam caLam = caLamOptional.get();
        if (adCaLamRepository.existsByTenCaLamIgnoreCaseAndIdNot(Helper.normalizeSpace(request.getTenCaLam()),caLam.getId())) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Tên ca làm đã tồn tại ");

        }
        if(adCaLamRepository.existsByMaMauIgnoreCaseAndIdNot(request.getMaMau(),caLam.getId())){
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Mã màu đã tồn tại");
        }
        if (adCaLamRepository.existsByThoiGianBatDauAndThoiGianKetThucAndIdNot(request.getThoiGianBatDau(),request.getThoiGianKetThuc(),caLam.getId())) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Khoảng  thời gian đã tồn tại ");
        }
        if (adCaLamRepository.isOverlappingCaLamForUpdate(request.getThoiGianBatDau(),request.getThoiGianKetThuc(),caLam.getId())) {
            return new ResponseObject<>(null, HttpStatus.BAD_REQUEST, "Khoảng  thời gian đã tồn tại ");
        }
        caLam.setTenCaLam(Helper.normalizeSpace(request.getTenCaLam()));
        caLam.setThoiGianBatDau(request.getThoiGianBatDau());
        caLam.setThoiGianKetThuc(request.getThoiGianKetThuc());
        caLam.setMaMau(request.getMaMau());
        adCaLamRepository.save(caLam);
        return new ResponseObject<>(null, HttpStatus.OK, "Cập nhâp ca làm thành công");
    }

    @Override
    public ResponseObject<?> changeStatusCaLam(String id) {
        Optional<CaLam>caLamOptional = adCaLamRepository.findById(id);
        if (!caLamOptional.isPresent()) {
            return new ResponseObject<>(null, HttpStatus.NOT_FOUND, "Ca làm không tồn tại");

        }
        CaLam caLam = caLamOptional.get();
        if(caLam.getTrangThai().equals(EntityStatus.ACTIVE)){
            caLam.setTrangThai(EntityStatus.INACTIVE);
        }
        else {
            caLam.setTrangThai(EntityStatus.ACTIVE);
        }
        adCaLamRepository.save(caLam);
        return new ResponseObject<>(null, HttpStatus.OK, "Thay đổi ca làm thành công");
    }
}
