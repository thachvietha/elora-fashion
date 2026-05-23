package udpm.hn.server.core.admin.lichlam.service;

import udpm.hn.server.core.admin.lichlam.dto.request.CopyWeekRequest;
import udpm.hn.server.core.admin.lichlam.dto.request.CopyMonthRequest;
import udpm.hn.server.core.admin.lichlam.dto.request.SaveLichLamRequest;
import udpm.hn.server.core.common.base.ResponseObject;

public interface LichLamService {
    ResponseObject<?> getLichLam(String startDate, String endDate);
    ResponseObject<?> saveLichLam(SaveLichLamRequest request);
    ResponseObject<?> copyPreviousWeek(CopyWeekRequest request);
    ResponseObject<?> copyPreviousMonth(CopyMonthRequest request);
}
