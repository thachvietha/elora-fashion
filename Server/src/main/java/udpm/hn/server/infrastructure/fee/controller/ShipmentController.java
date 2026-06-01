package udpm.hn.server.infrastructure.fee.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.server.infrastructure.constant.MappingConstants;
import udpm.hn.server.infrastructure.fee.dto.request.ShipmentFeeRequest;
import udpm.hn.server.infrastructure.fee.dto.response.ShipmentFeeResponse;
import udpm.hn.server.infrastructure.fee.service.GhtkShipmentService;
import udpm.hn.server.utils.Helper;

@RestController
@RequestMapping(MappingConstants.API_SHIPPING)
@RequiredArgsConstructor
public class ShipmentController {

    private final GhtkShipmentService ghtkShipmentService;

    /**
     * Tính phí vận chuyển GHTK
     * GET /api/shipment/fee?pick_province=...&pick_district=...&province=...&district=...&weight=...
     */
    @GetMapping("/fee")
    public ResponseEntity<?> getFee(@Valid @ModelAttribute ShipmentFeeRequest request) {
        return Helper.createResponseEntity(ghtkShipmentService.getShipmentFee(request));
    }
}