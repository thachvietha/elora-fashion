package udpm.hn.server.core.admin.lichlam.controller;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import udpm.hn.server.core.admin.lichlam.dto.request.CopyWeekRequest;
import udpm.hn.server.core.admin.lichlam.dto.request.CopyMonthRequest;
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

    @GetMapping()
    public ResponseEntity<?> getLichLam(
            @RequestParam(name = "startDate") String startDate,
            @RequestParam(name = "endDate") String endDate
    ) {
        return Helper.createResponseEntity(lichLamService.getLichLam(startDate, endDate));
    }

    @PostMapping()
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
}
