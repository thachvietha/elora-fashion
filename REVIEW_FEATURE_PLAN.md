# Kế hoạch tính năng: Đánh giá sản phẩm + AI Kiểm duyệt

> Phiên bản: 2.0 — 2026-06-25  
> Dự án: Elora Fashion DATN

---

## 0. Quyết định thiết kế (đã chốt)

| # | Câu hỏi | Quyết định |
|---|---------|-----------|
| 1 | Ảnh đánh giá | Upload Cloudinary (đã có sẵn). **Reuse entity `HinhAnh`** bằng cách thêm nullable FK `danh_gia_id`. Một hàng `HinhAnh` thuộc HOẶC là `SanPhamChiTiet` HOẶC là `DanhGia`. |
| 2 | Ai được đánh giá | **Bắt buộc đã mua** — backend kiểm tra `HoaDon.trangThai = DA_HOAN_THANH` và chứa `SanPham` đó. Chưa mua chỉ đọc. |
| 3 | Sửa / xoá | Cho phép **bất kỳ lúc nào, không giới hạn thời gian**. Khi sửa, AI chạy lại để kiểm duyệt nội dung mới. |
| 4 | Thông báo AI xoá | **Không gửi email**. |
| 5 | Admin reply | **Có** — admin có thể phản hồi mỗi đánh giá (1 reply/đánh giá). Lưu thẳng vào cột `phan_hoi_admin` + `ngay_phan_hoi` trong bảng `danh_gia`. |

---

## 1. Thay đổi Database

### 1.1 Bảng `danh_gia` (mới)

```sql
CREATE TABLE danh_gia (
    id               VARCHAR(36) PRIMARY KEY,          -- UUID (PrimaryEntity)
    trang_thai       VARCHAR(30) DEFAULT 'HIEN_THI',   -- PrimaryEntity.trangThai
    san_pham_id      VARCHAR(36) NOT NULL,
    khach_hang_id    VARCHAR(36) NOT NULL,
    hoa_don_id       VARCHAR(36) NOT NULL,             -- bắt buộc, xác nhận đã mua
    so_sao           TINYINT     NOT NULL,             -- 1..5
    noi_dung         TEXT        NOT NULL,
    ai_ket_qua       VARCHAR(20),                      -- OK | BAD | SPAM | null
    ai_ly_do         TEXT,
    phan_hoi_admin   TEXT,                             -- reply của admin (nullable)
    ngay_phan_hoi    BIGINT,
    ngay_tao         BIGINT,
    ngay_cap_nhat    BIGINT,

    CONSTRAINT uq_dg_kh_sp UNIQUE (khach_hang_id, san_pham_id),
    FOREIGN KEY (san_pham_id)   REFERENCES san_pham(id),
    FOREIGN KEY (khach_hang_id) REFERENCES khach_hang(id),
    FOREIGN KEY (hoa_don_id)    REFERENCES hoa_don(id)
);
```

> `trang_thai` dùng lại cột của `PrimaryEntity`:  
> `HIEN_THI` (1) | `AN` (0) | `CHO_DUYET` (2)  
> Hoặc dùng enum riêng `TrangThaiDanhGia` cho rõ ràng hơn.

### 1.2 Sửa bảng `hinh_anh` (thêm 1 cột)

```sql
ALTER TABLE hinh_anh
    ADD COLUMN danh_gia_id VARCHAR(36) NULL,
    ADD FOREIGN KEY (danh_gia_id) REFERENCES danh_gia(id) ON DELETE CASCADE;
```

> `sanPhamChiTiet` + `danhGia` đều nullable. Một hàng thuộc một trong hai.  
> Hibernate `ddl-auto=update` tự thêm cột khi khởi động.

### 1.3 Sửa bảng `san_pham` (thêm 2 cột)

```sql
ALTER TABLE san_pham
    ADD COLUMN diem_trung_binh  DECIMAL(3,2) DEFAULT 0.00,
    ADD COLUMN so_luong_danh_gia INT          DEFAULT 0;
```

> Cập nhật 2 cột này mỗi khi thêm / sửa / xoá `DanhGia`.

---

## 2. Backend — Thay đổi Entity

### 2.1 Sửa `HinhAnh.java` (thêm FK)

```java
// Thêm vào entity HinhAnh — SanPhamChiTiet giữ nguyên (nullable)
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "danh_gia_id")
private DanhGia danhGia;
```

### 2.2 Entity mới `DanhGia.java`

```java
@Entity
@Table(name = "danh_gia")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@DynamicUpdate
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DanhGia extends PrimaryEntity implements Serializable {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "san_pham_id", nullable = false)
    SanPham sanPham;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "khach_hang_id", nullable = false)
    KhachHang khachHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hoa_don_id", nullable = false)
    HoaDon hoaDon;                      // bắt buộc — xác nhận mua hàng

    @Column(name = "so_sao", nullable = false)
    Integer soSao;                       // 1..5

    @Column(name = "noi_dung", columnDefinition = "TEXT", nullable = false)
    String noiDung;

    @Column(name = "ai_ket_qua", length = 20)
    String aiKetQua;                     // "OK" | "BAD" | "SPAM"

    @Column(name = "ai_ly_do", columnDefinition = "TEXT")
    String aiLyDo;

    @Column(name = "phan_hoi_admin", columnDefinition = "TEXT")
    String phanHoiAdmin;                 // reply của admin (null nếu chưa reply)

    @Column(name = "ngay_phan_hoi")
    Long ngayPhanHoi;

    @OneToMany(mappedBy = "danhGia", cascade = CascadeType.ALL, orphanRemoval = true)
    List<HinhAnh> anhList = new ArrayList<>();
}
```

### 2.3 Sửa `SanPham.java` (thêm 2 field)

```java
@Column(name = "diem_trung_binh")
BigDecimal diemTrungBinh = BigDecimal.ZERO;

@Column(name = "so_luong_danh_gia")
Integer soLuongDanhGia = 0;
```

---

## 3. Trạng thái đánh giá

```
Khách submit
     │
     ├─► AI: OK   ──────► trangThai = HIEN_THI  ◄──────────────────────┐
     │                                                                   │
     ├─► AI: BAD/SPAM ──► trangThai = AN                                │
     │                         │                                         │
     └─► AI lỗi/timeout ──► trangThai = CHO_DUYET                      │
                                   │                                     │
                              Admin duyệt ────────────────────────────────┘

Admin luôn có thể đổi trạng thái bất kỳ lúc nào (hiện / ẩn / xoá).
Khi khách CHỈNH SỬA đánh giá → AI chạy lại, trạng thái reset về CHO_DUYET
  rồi cập nhật theo kết quả AI mới.
```

---

## 4. Backend — Cấu trúc Package

```
core/
├── customer/
│   ├── controller/
│   │     └── CustomerDanhGiaController.java        (MỚI)
│   ├── dto/
│   │   ├── request/
│   │   │     ├── GuiDanhGiaRequest.java             (MỚI)
│   │   │     └── SuaDanhGiaRequest.java             (MỚI)
│   │   └── response/
│   │         ├── DanhGiaResponse.java               (MỚI)
│   │         └── ThongKeDanhGiaResponse.java        (MỚI)
│   ├── repository/
│   │     └── CustomerDanhGiaRepository.java         (MỚI)
│   └── service/
│         ├── CustomerDanhGiaService.java            (MỚI)
│         └── impl/CustomerDanhGiaServiceImpl.java   (MỚI)
│
├── admin/
│   └── danhgia/                                     (MỚI)
│         ├── controller/AdminDanhGiaController.java
│         ├── dto/request/AdminSuaTrangThaiRequest.java
│         ├── dto/request/AdminPhanHoiRequest.java
│         ├── dto/response/AdminDanhGiaResponse.java
│         ├── repository/AdminDanhGiaRepository.java
│         └── service/impl/AdminDanhGiaServiceImpl.java
│
└── infrastructure/
      └── ai/
            └── AiModerationService.java             (MỚI)
```

---

## 5. API Endpoints

### 5.1 Customer (yêu cầu JWT khách hàng)

| Method | URL | Mô tả |
|--------|-----|-------|
| `POST` | `/api/v1/customer/danh-gia` | Gửi đánh giá mới |
| `PUT` | `/api/v1/customer/danh-gia/{id}` | Sửa đánh giá (AI chạy lại) |
| `DELETE` | `/api/v1/customer/danh-gia/{id}` | Xoá đánh giá của mình |
| `GET` | `/api/v1/customer/danh-gia/kiem-tra/{sanPhamId}` | `{ daMua, daDanhGia, danhGiaId? }` |

### 5.2 Public (không cần auth)

| Method | URL | Mô tả |
|--------|-----|-------|
| `GET` | `/api/v1/public/danh-gia/{sanPhamId}` | Danh sách đánh giá (phân trang, filter sao) |
| `GET` | `/api/v1/public/danh-gia/{sanPhamId}/thong-ke` | Điểm TB + phân bố sao |

### 5.3 Admin (yêu cầu JWT admin)

| Method | URL | Mô tả |
|--------|-----|-------|
| `GET` | `/api/v1/admin/danh-gia` | Toàn bộ đánh giá (filter trạng thái/sản phẩm/AI) |
| `PATCH` | `/api/v1/admin/danh-gia/{id}/trang-thai` | Thay đổi HIEN_THI ↔ AN |
| `POST` | `/api/v1/admin/danh-gia/{id}/phan-hoi` | Thêm/sửa reply của admin |
| `DELETE` | `/api/v1/admin/danh-gia/{id}` | Xoá cứng |

### 5.4 Upload ảnh (dùng lại endpoint có sẵn)

```
POST /api/v1/cloud/upload
Content-Type: multipart/form-data
→ { "url": "https://res.cloudinary.com/..." }
```

> Frontend upload ảnh trước, nhận URL, rồi gửi URL cùng với `GuiDanhGiaRequest`.

---

## 6. Service Logic Chi Tiết

### 6.1 `guiDanhGia(request, email, khachHangId)`

```
1. Load KhachHang bằng khachHangId
2. Load HoaDon bằng request.hoaDonId, kiểm tra:
   a. hoaDon.khachHang.id == khachHangId (owner check)
   b. hoaDon.trangThaiHoaDon == DA_HOAN_THANH
   c. HoaDonChiTiet trong hoaDon có chứa sanPhamId không
      (JOIN: hoa_don_chi_tiet → san_pham_chi_tiet → san_pham)
3. Kiểm tra chưa có DanhGia cho (khachHangId, sanPhamId) → throw nếu trùng
4. Tạo DanhGia, trangThai = CHO_DUYET
5. Gọi aiModerationService.phanLoai(noiDung):
   - OK   → trangThai = HIEN_THI
   - BAD  → trangThai = AN, lưu aiKetQua + aiLyDo
   - SPAM → trangThai = AN, lưu aiKetQua + aiLyDo
   - Lỗi  → trangThai = CHO_DUYET (admin duyệt thủ công)
6. Lưu DanhGia
7. Lưu ảnh: với mỗi URL trong request.anhUrls:
   - Tạo HinhAnh mới { duongDanAnh=url, danhGia=entity, sanPhamChiTiet=null, laAnhChinh=false }
8. Cập nhật SanPham.diemTrungBinh + soLuongDanhGia (chỉ tính các HIEN_THI)
9. Return DanhGiaResponse
```

### 6.2 `suaDanhGia(id, request, khachHangId)`

```
1. Load DanhGia, kiểm tra owner (danhGia.khachHang.id == khachHangId)
2. Cập nhật soSao, noiDung
3. Reset: trangThai = CHO_DUYET, aiKetQua = null, aiLyDo = null
4. Chạy lại AI → cập nhật trangThai theo kết quả mới
5. Xử lý ảnh: xoá ảnh cũ (orphanRemoval=true), thêm ảnh mới từ request.anhUrls
6. Cập nhật lại SanPham.diemTrungBinh + soLuongDanhGia
```

### 6.3 `xoaDanhGia(id, khachHangId)`

```
1. Load DanhGia, kiểm tra owner
2. Delete (cascade xoá HinhAnh liên quan)
3. Cập nhật lại SanPham.diemTrungBinh + soLuongDanhGia
```

### 6.4 Cập nhật điểm SanPham (helper)

```java
private void capNhatDiemSanPham(String sanPhamId) {
    // SELECT AVG(so_sao), COUNT(*) FROM danh_gia
    // WHERE san_pham_id = ? AND trang_thai = 'HIEN_THI'
    Object[] stats = repository.getThongKe(sanPhamId);
    sanPham.setDiemTrungBinh(/* avg */ stats[0]);
    sanPham.setSoLuongDanhGia(/* count */ stats[1]);
    sanPhamRepository.save(sanPham);
}
```

---

## 7. AI Kiểm duyệt — `AiModerationService`

### 7.1 Cách gọi API

Dùng `RestTemplate` (đã có sẵn trong Spring Boot) — không cần thêm thư viện.

```java
@Service
public class AiModerationService {

    private static final String ANTHROPIC_URL = "https://api.anthropic.com/v1/messages";

    @Value("${ai.moderation.api-key}")
    private String apiKey;

    @Value("${ai.moderation.enabled:true}")
    private boolean enabled;

    public ModerationResult phanLoai(String noiDung) {
        if (!enabled) return ModerationResult.ok();
        // Gọi Claude Haiku với prompt bên dưới
        // Parse JSON response → ModerationResult { label, reason }
    }
}
```

### 7.2 Prompt

```
SYSTEM:
Bạn là hệ thống kiểm duyệt đánh giá sản phẩm cho website thương mại điện tử Elora Fashion.
Phân loại nội dung theo 3 nhãn:
- OK:   Đánh giá hợp lệ về sản phẩm, có thể hiển thị
- BAD:  Chứa từ ngữ thô tục, xúc phạm, kỳ thị, nội dung không phù hợp
- SPAM: Quảng cáo, link ngoài, ký tự rác, lặp lại vô nghĩa, nội dung không liên quan sản phẩm

Chỉ trả về JSON hợp lệ, không giải thích:
{"label":"OK|BAD|SPAM","reason":"để trống nếu OK, ngắn gọn nếu không"}

USER:
"""
{noiDung}
"""
```

### 7.3 Cấu hình `application.properties`

```properties
ai.moderation.enabled=true
ai.moderation.api-key=${ANTHROPIC_API_KEY}
ai.moderation.model=claude-haiku-4-5-20251001
ai.moderation.timeout-ms=5000
```

> **Biến môi trường**: đặt `ANTHROPIC_API_KEY` trong `.env` hoặc cấu hình IntelliJ Run.  
> **Không commit API key** vào git — thêm vào `.gitignore` nếu cần.

### 7.4 Bảng xử lý lỗi

| Tình huống | `aiKetQua` | `trangThai` |
|-----------|-----------|------------|
| Claude → `OK` | `OK` | `HIEN_THI` |
| Claude → `BAD` | `BAD` | `AN` |
| Claude → `SPAM` | `SPAM` | `AN` |
| Timeout / lỗi mạng | `null` | `CHO_DUYET` |
| `enabled=false` | `SKIP` | `HIEN_THI` |

---

## 8. Frontend — Vue 3

### 8.1 File mới

```
Client/src/
├── service/api/
│   ├── customer/danhgia.ts             (MỚI)
│   └── public/danhgia.ts               (MỚI – không cần auth)
│
└── components/customer/review/
      ├── ReviewSection.vue             (MỚI – container tổng, nhúng vào ProductDetail)
      ├── ReviewStarSummary.vue         (MỚI – điểm TB + phân bố sao dạng bar)
      ├── ReviewForm.vue                (MỚI – form gửi/sửa)
      ├── ReviewList.vue                (MỚI – danh sách + phân trang)
      └── ReviewItem.vue               (MỚI – 1 card đánh giá)
```

### 8.2 Tích hợp vào `ProductDetail.vue`

```vue
<!-- Thêm vào cuối template, sau phần "Thông số sản phẩm" -->
<ReviewSection
  :san-pham-id="productDetail.id"
  :diem-trung-binh="productDetail.diemTrungBinh"
  :so-luong-danh-gia="productDetail.soLuongDanhGia"
/>
```

### 8.3 Mockup UI

#### `ReviewStarSummary.vue`
```
┌─────────────────────────────────────────────┐
│  ĐÁNH GIÁ SẢN PHẨM                         │
│  ─────────────────────────────────────────  │
│                                             │
│    ⭐ 4.3                  5★ ██████░  18  │
│    trên 5                  4★ ███░░░░   6  │
│    28 đánh giá             3★ █░░░░░░   3  │
│                            2★ ░░░░░░░   1  │
│                            1★ ░░░░░░░   0  │
│                                             │
│  [Tất cả] [5★] [4★] [3★] [2★] [1★]        │
└─────────────────────────────────────────────┘
```

#### `ReviewForm.vue`
```
┌─────────────────────────────────────────────┐
│  ✍️ Đánh giá của bạn                        │
│                                             │
│  Chất lượng sản phẩm:                      │
│  ☆ ☆ ☆ ☆ ☆  ← click để chọn sao           │
│                                             │
│  ┌───────────────────────────────────────┐  │
│  │ Chia sẻ cảm nhận của bạn về sản phẩm │  │
│  │                                       │  │
│  │                                       │  │
│  └───────────────────────────────────────┘  │
│                                             │
│  Thêm ảnh (tối đa 5):                      │
│  [+ Chọn ảnh]  🖼 🖼 🖼                    │
│                                             │
│              [Huỷ]  [Gửi đánh giá  →]     │
└─────────────────────────────────────────────┘
```
> Chỉ hiện khi: `authStore.isLogin && daMua && !daDanhGia`  
> Nếu chưa đăng nhập → nút "Đăng nhập để đánh giá"  
> Nếu đã đăng nhập nhưng chưa mua → "Mua sản phẩm để đánh giá"

#### `ReviewItem.vue`
```
┌─────────────────────────────────────────────┐
│  👤 Nguy***ng      ★★★★★     12/06/2026    │
│                            ✓ Đã mua hàng   │
│                                             │
│  "Áo rất đẹp, vải mềm mại, giao nhanh."   │
│                                             │
│  [🖼 ảnh1] [🖼 ảnh2]                       │
│                                             │
│  ──── Phản hồi từ Elora Fashion ────────   │  ← chỉ hiện nếu có phanHoiAdmin
│  "Cảm ơn bạn đã ủng hộ shop! 💛"          │
│                                         👍 │
│                                             │
│  [Sửa] [Xoá]                               │  ← chỉ hiện với chủ review
└─────────────────────────────────────────────┘
```

### 8.4 Types — `danhgia.ts`

```typescript
export interface GuiDanhGiaRequest {
  sanPhamId: string
  hoaDonId: string        // bắt buộc — xác nhận đã mua
  soSao: number           // 1..5
  noiDung: string
  anhUrls: string[]       // URLs đã upload Cloudinary trước
}

export interface DanhGiaResponse {
  id: string
  tenKhachHang: string    // đã mask: "Nguy***ng"
  soSao: number
  noiDung: string
  anhUrls: string[]
  phanHoiAdmin: string | null
  ngayPhanHoi: number | null
  ngayTao: number
  laOfMine: boolean       // true nếu đang xem đúng chủ review
}

export interface ThongKeDanhGiaResponse {
  diemTrungBinh: number   // e.g. 4.3
  soLuongDanhGia: number  // e.g. 28
  phanBo: Record<number, number>  // { 5: 18, 4: 6, 3: 3, 2: 1, 1: 0 }
}

export interface KiemTraDanhGiaResponse {
  daMua: boolean
  daDanhGia: boolean
  danhGiaId?: string      // có thì cho phép sửa
  hoaDonId?: string       // để pre-fill form
}
```

---

## 9. Admin Panel — Quản lý đánh giá

### 9.1 Trang danh sách (`AdminDanhGiaPage.vue`)

```
Filter: [Trạng thái ▼] [Sản phẩm ▼] [AI kết quả ▼] [Tìm kiếm...]

┌─────┬──────────────┬───────┬────────┬─────────┬───────────────┬─────────┐
│ Mã  │ Sản phẩm     │ Sao   │ AI     │ TT      │ Ngày          │ Hành động│
├─────┼──────────────┼───────┼────────┼─────────┼───────────────┼─────────┤
│ ... │ Áo Polo...   │ ★★★★★ │ OK     │ Hiện   │ 12/06/2026    │ ✏ 🗑    │
│ ... │ Váy hoa...   │ ★☆☆☆☆ │ BAD    │ Ẩn     │ 11/06/2026    │ 👁 🗑    │
│ ... │ Quần jean... │ ★★★☆☆ │ SPAM   │ Ẩn     │ 10/06/2026    │ 👁 🗑    │
│ ... │ Áo sơ mi...  │ ★★★★☆ │ --     │ Chờ    │ 09/06/2026    │ 👁✅🚫🗑 │
└─────┴──────────────┴───────┴────────┴─────────┴───────────────┴─────────┘
```

Với hàng CHO_DUYET: nút ✅ (duyệt → Hiện) và 🚫 (từ chối → Ẩn).

### 9.2 Modal chi tiết + Reply

Khi click vào 1 đánh giá, mở drawer/modal hiển thị:
- Nội dung đầy đủ + ảnh
- Lý do AI từ chối (nếu có)
- Ô textarea để admin nhập `phanHoiAdmin`
- Button "Lưu phản hồi"

---

## 10. Thứ tự Thực hiện (Implementation Order)

### Phase 1 — Entity + DB (0.5 ngày)
- [ ] 1.1 Tạo entity `DanhGia.java`
- [ ] 1.2 Sửa `HinhAnh.java` thêm `@ManyToOne DanhGia danhGia`
- [ ] 1.3 Sửa `SanPham.java` thêm `diemTrungBinh`, `soLuongDanhGia`
- [ ] 1.4 Khởi động server → Hibernate tự tạo/cập nhật bảng → kiểm tra DB

### Phase 2 — Backend Customer (1.5 ngày)
- [ ] 2.1 Tạo `CustomerDanhGiaRepository` với các query:
  - `findBySanPhamIdAndTrangThaiHienThi` (phân trang, public)
  - `countAndAvgBySanPhamId` (thống kê)
  - `existsByKhachHangIdAndSanPhamId`
  - `kiemTraDaMua` (check HoaDon + HoaDonChiTiet + SanPham)
- [ ] 2.2 Tạo DTOs (request + response)
- [ ] 2.3 Tạo `CustomerDanhGiaServiceImpl` (tạm thời bỏ qua AI: trangThai = HIEN_THI)
- [ ] 2.4 Tạo `CustomerDanhGiaController` + public endpoints
- [ ] 2.5 Test bằng Postman: gửi, sửa, xoá, kiểm tra

### Phase 3 — AI Moderation (1 ngày)
- [ ] 3.1 Tạo `AiModerationService.java` (gọi Claude Haiku qua RestTemplate)
- [ ] 3.2 Tích hợp vào service: `guiDanhGia` + `suaDanhGia`
- [ ] 3.3 Test: comment OK → HIEN_THI; comment chứa từ xấu → AN
- [ ] 3.4 Test fallback: tắt API key → CHO_DUYET

### Phase 4 — Admin Backend (0.5 ngày)
- [ ] 4.1 Tạo `AdminDanhGiaRepository` + `AdminDanhGiaServiceImpl`
- [ ] 4.2 Tạo `AdminDanhGiaController` (list, đổi trạng thái, reply, xoá)

### Phase 5 — Frontend (2.5 ngày)
- [ ] 5.1 Tạo `service/api/customer/danhgia.ts` + `service/api/public/danhgia.ts`
- [ ] 5.2 Component `ReviewStarSummary.vue`
- [ ] 5.3 Component `ReviewItem.vue` (mask tên, ảnh, reply admin, nút sửa/xoá)
- [ ] 5.4 Component `ReviewList.vue` (phân trang + filter theo sao)
- [ ] 5.5 Component `ReviewForm.vue`:
  - Star picker (click)
  - Upload ảnh: call `/api/v1/cloud/upload` → lấy URL → preview
  - Submit → `guiDanhGia`
- [ ] 5.6 Component `ReviewSection.vue` (container tổng)
- [ ] 5.7 Tích hợp vào `ProductDetail.vue`:
  - Nhúng `<ReviewSection>`
  - Cập nhật kiểu `CustomerSanPhamDetailResponse` thêm 2 field mới

### Phase 6 — Admin Frontend (1 ngày)
- [ ] 6.1 Trang `AdminDanhGiaPage.vue` (bảng + filter)
- [ ] 6.2 Modal chi tiết + ô phản hồi admin
- [ ] 6.3 Thêm vào sidebar admin

### Phase 7 — Hoàn thiện (0.5 ngày)
- [ ] 7.1 Mask tên khách hàng ở backend (helper trong response DTO)
- [ ] 7.2 Giới hạn ảnh tối đa 5/đánh giá (validate frontend + backend)
- [ ] 7.3 Test end-to-end: mua → hoàn thành đơn → đánh giá → AI duyệt → hiện lên sản phẩm
- [ ] 7.4 Test edge case: đánh giá 2 lần cùng sản phẩm, submit khi chưa mua

**Tổng ước tính: ~7–8 ngày làm việc**

---

## 11. Lưu ý bảo mật & kỹ thuật

| Vấn đề | Giải pháp |
|--------|----------|
| Review giả (chưa mua) | Backend query xác nhận `HoaDon.trangThai = DA_HOAN_THANH` + contains `sanPhamId` |
| Spam nhiều review | DB constraint `UNIQUE (khach_hang_id, san_pham_id)` |
| XSS | Backend trim + sanitize text; frontend render text thuần (không dùng `v-html`) |
| Lộ API Key | Biến môi trường `ANTHROPIC_API_KEY`, không commit vào git |
| Upload ảnh lạ | Validate MIME type + size ở backend cloudinary service trước khi upload |
| Race condition cập nhật điểm | Dùng `@Transactional` + cập nhật trong cùng transaction |
| Mask tên | `"Nguyễn Văn An"` → `"Ngu***An"` — xử lý ở response DTO |
