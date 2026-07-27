package udpm.hn.server.core.admin.kieudang.controller;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.server.core.admin.kieudang.dto.request.AddKieuDangRequest;
import udpm.hn.server.core.admin.kieudang.dto.request.SearchKieuDangRequest;
import udpm.hn.server.core.admin.kieudang.service.KieuDangService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

@RestController
@RequestMapping(MappingConstants.API_ADMIN_KIEU_DANG)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class KieuDangController {

    KieuDangService kieuDangService;

    @GetMapping
    public ResponseEntity<?> getAllKieuDang(SearchKieuDangRequest request) {
        return Helper.createResponseEntity(kieuDangService.getAllKieuDang(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getDetailKieuDang(@PathVariable String id) {
        return Helper.createResponseEntity(kieuDangService.getDetailKieuDang(id));
    }

    @PostMapping
    public ResponseEntity<?> addKieuDang(@Valid @RequestBody AddKieuDangRequest request) {
        return Helper.createResponseEntity(kieuDangService.addKieuDang(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateKieuDang(
            @PathVariable String id, @Valid @RequestBody AddKieuDangRequest request) {
        return Helper.createResponseEntity(kieuDangService.updateKieuDang(id, request));
    }

    @PatchMapping("/{id}/trang-thai")
    public ResponseEntity<?> changeStatusKieuDang(@PathVariable String id) {
        return Helper.createResponseEntity(kieuDangService.changeStatusKieuDang(id));
    }
}
