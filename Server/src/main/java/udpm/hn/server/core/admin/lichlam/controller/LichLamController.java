package udpm.hn.server.core.admin.lichlam.controller;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import udpm.hn.server.core.admin.lichlam.dto.request.CopyMonthRequest;
import udpm.hn.server.core.admin.lichlam.dto.request.CopyWeekRequest;
import udpm.hn.server.core.admin.lichlam.dto.request.SaveLichLamRequest;
import udpm.hn.server.core.admin.lichlam.service.LichLamService;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_LICH_LAM)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LichLamController {

    LichLamService lichLamService;

    @GetMapping
    public ResponseEntity<?> getLichLam(
            @RequestParam(name = "startDate") String startDate,
            @RequestParam(name = "endDate") String endDate) {
        return Helper.createResponseEntity(lichLamService.getLichLam(startDate, endDate));
    }

    @PostMapping
    public ResponseEntity<?> saveLichLam(@RequestBody SaveLichLamRequest request) {
        return Helper.createResponseEntity(lichLamService.saveLichLam(request));
    }

    @PostMapping("/sao-chep")
    public ResponseEntity<?> copyPreviousWeek(@RequestBody CopyWeekRequest request) {
        return Helper.createResponseEntity(lichLamService.copyPreviousWeek(request));
    }

    @PostMapping("/sao-chep-thang")
    public ResponseEntity<?> copyPreviousMonth(@RequestBody CopyMonthRequest request) {
        return Helper.createResponseEntity(lichLamService.copyPreviousMonth(request));
    }

    @GetMapping("/template")
    public ResponseEntity<ByteArrayResource> downloadTemplate() {
        ByteArrayResource resource = lichLamService.downloadTemplate();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=template_lich_lam_viec.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .contentLength(resource.contentLength())
                .body(resource);
    }

    @PostMapping("/import")
    public ResponseEntity<?> importLichLam(@RequestParam("file") MultipartFile file) {
        return Helper.createResponseEntity(lichLamService.importLichLam(file));
    }
}