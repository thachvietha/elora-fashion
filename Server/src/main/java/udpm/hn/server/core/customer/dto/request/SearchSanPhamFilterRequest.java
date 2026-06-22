package udpm.hn.server.core.customer.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import udpm.hn.server.core.common.base.PageableRequest;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class SearchSanPhamFilterRequest extends PageableRequest {
    String tenOrMa;
    List<String> thuongHieuIds;
    List<String> kichCoIds;
    List<String> mauSacIds;
    List<String> chatLieuIds;
    List<String> coAoIds;
    List<String> tayAoIds;
    BigDecimal minGia;
    BigDecimal maxGia;

    private static final List<String> NO_FILTER_IDS = Collections.singletonList("__NO_FILTER__");

    public boolean hasThuongHieuFilter() {
        return hasFilter(thuongHieuIds);
    }

    public boolean hasKichCoFilter() {
        return hasFilter(kichCoIds);
    }

    public boolean hasMauSacFilter() {
        return hasFilter(mauSacIds);
    }

    public boolean hasChatLieuFilter() {
        return hasFilter(chatLieuIds);
    }

    public boolean hasCoAoFilter() {
        return hasFilter(coAoIds);
    }

    public boolean hasTayAoFilter() {
        return hasFilter(tayAoIds);
    }

    public List<String> getThuongHieuIdsForQuery() {
        return idsForQuery(thuongHieuIds);
    }

    public List<String> getKichCoIdsForQuery() {
        return idsForQuery(kichCoIds);
    }

    public List<String> getMauSacIdsForQuery() {
        return idsForQuery(mauSacIds);
    }

    public List<String> getChatLieuIdsForQuery() {
        return idsForQuery(chatLieuIds);
    }

    public List<String> getCoAoIdsForQuery() {
        return idsForQuery(coAoIds);
    }

    public List<String> getTayAoIdsForQuery() {
        return idsForQuery(tayAoIds);
    }

    private boolean hasFilter(List<String> ids) {
        return ids != null && !ids.isEmpty();
    }

    private List<String> idsForQuery(List<String> ids) {
        return hasFilter(ids) ? ids : NO_FILTER_IDS;
    }
}
