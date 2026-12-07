# Tổng quan hệ thống quản lý gara ô tô CarZone

> Tài liệu này tổng hợp hiện trạng nghiệp vụ, chức năng và kiến trúc của CarZone từ mã nguồn, migration và tài liệu nghiệp vụ trong repository. “GaraOTO” là cách gọi sản phẩm trong yêu cầu; tên dự án/mã nguồn là **CarZone**.
>
> Nội dung mô tả thiết kế đang có trong repository, không xác nhận mọi môi trường CSDL đã chạy cùng phiên bản. Cần kiểm tra Flyway history của đúng DB trước khi triển khai.

## 1. Mục tiêu hệ thống

CarZone là ứng dụng desktop nội bộ hỗ trợ vòng đời phục vụ xe tại gara: quản lý khách hàng và xe, tiếp nhận sửa chữa, phân công kỹ thuật viên, báo giá, ghi nhận công việc thực hiện, xuất hóa đơn/thu tiền, đổi trả/bảo hành, quản lý tồn linh kiện và nhập hàng, thống kê, sao lưu/phục hồi.

Hệ thống có ba vai trò chính: **Chủ cửa hàng (CCH)**, **Tiếp nhận viên (TNV)** và **Kỹ thuật viên (KTV)**. Nhiều máy trạm có thể kết nối cùng SQL Server; quyền được kiểm tra theo tài khoản, vai trò nghiệp vụ và cấu hình quyền màn hình riêng (nếu có).

## 2. Vai trò và trách nhiệm

| Vai trò | Nghiệp vụ chính | Giới hạn quan trọng |
|---|---|---|
| **CCH** | Quản lý dịch vụ, linh kiện/kho, khuyến mãi, nhân viên/tài khoản; xem báo cáo; đặt nhập linh kiện và xác nhận số thực nhận; quản trị sao lưu/phục hồi. | Không lập/tìm kiếm/xử lý phiếu đổi trả trong luồng hiện hành; không thay KTV phân loại linh kiện khách trả. |
| **TNV** | Quản lý khách/xe; tiếp nhận xe; lập phiếu sửa chữa và phân công KTV; lập hóa đơn/thu tiền; lập phiếu đổi trả; xác nhận hoàn tiền đã thực trả hoặc xác nhận bàn giao hàng đổi. | Không sửa dịch vụ/linh kiện thực tế do KTV ghi nhận; không phân loại linh kiện khách giao lại. |
| **KTV** | Xem phiếu được giao; báo giá; ghi dịch vụ và linh kiện thực tế; cập nhật trạng thái sửa chữa; xử lý kỹ thuật phiếu đổi trả được giao. | Chỉ cập nhật phiếu mình phụ trách; không lập hóa đơn/thu tiền; không gửi yêu cầu nhập hàng. |

Quyền truy cập riêng do CCH cấu hình chỉ mở/ẩn chức năng ứng dụng; không biến TNV thành KTV hoặc cấp quyền ghi nghiệp vụ của vai trò khác. Business vẫn kiểm tra vai trò thực tế trong session.

## 3. Kiến trúc phần mềm

```mermaid
flowchart LR
    UI[Presentation: Java Swing] --> BL[Business Logic]
    BL --> DAO[DAO: JDBC thuần]
    DAO --> DB[(SQL Server)]
    E[Entity / Enum] -. dữ liệu nghiệp vụ .-> BL
    E -. ánh xạ ResultSet .-> DAO
    S[UserSession] --> BL
    C[DbUtil / DatabaseConfig] --> DAO
```

### UI — `src/ui`

- Hiển thị màn hình, bảng, bộ lọc, hộp thoại và nhận thao tác người dùng.
- Gọi Business; tác vụ I/O dài chạy bằng `SwingWorker` để không khóa giao diện.
- Không viết SQL, không gọi `DbUtil`/DAO trực tiếp và không quyết định luật nghiệp vụ.
- `MainFrame` chứa header, sidebar theo vai trò và vùng trang `CardLayout`.

### Business — `src/business`

- Là nơi xử lý quyền, validate nghiệp vụ, tính tạm tính/thuế/khuyến mãi/thống kê, điều phối DAO và dịch lỗi DB thành thông báo phù hợp.
- Không phụ thuộc Swing/AWT và không viết SQL.
- Java kiểm tra sớm; DB kiểm tra lại các ràng buộc quan trọng. Java không tự sinh mã do procedure đảm nhiệm, không tự cộng/trừ tồn kho do trigger/procedure DB đảm nhiệm.

### DAO, Entity, Session và SQL Server

- `src/dao`: truy vấn/cập nhật JDBC qua `DbUtil.getConnection()`, tài nguyên đóng bằng `try-with-resources`.
- `src/entity`: POJO dữ liệu nghiệp vụ; `src/enums`: vai trò, trạng thái, phương thức và hướng xử lý.
- `session.UserSession`: nhân viên/vai trò/quyền của phiên.
- SQL Server bảo vệ khóa ngoại, CHECK/UNIQUE, trạng thái, số lượng, sinh mã, transaction và tồn kho.
- Migration Flyway mới nằm tại `infra/database/fly_way_migrations/`; không sửa migration lịch sử.

## 4. Chức năng theo vai trò

### Chủ cửa hàng

- Dashboard và thống kê doanh thu.
- Quản lý dịch vụ; quản lý linh kiện, tồn khả dụng và tồn lỗi.
- Cảnh báo tồn thấp; gửi yêu cầu nhập cho nhà cung cấp và xác nhận số thực nhận.
- Quản lý khuyến mãi, nhân viên, tài khoản và quyền chức năng.
- Sao lưu/phục hồi CSDL, xem thông tin cá nhân và tra cứu theo quyền.

### Tiếp nhận viên

- Dashboard/thống kê tiếp nhận.
- Hồ sơ khách hàng, xe.
- Tiếp nhận xe, lập phiếu sửa chữa, phân công KTV.
- Danh sách hóa đơn chờ thanh toán, lịch sử hóa đơn, thu tiền.
- Lập/quản lý phiếu đổi trả; xác nhận hoàn tiền hoặc bàn giao đổi mới.
- Tra cứu và hồ sơ cá nhân.

### Kỹ thuật viên

- Dashboard kỹ thuật, thống kê năng suất cá nhân.
- Danh sách phiếu được phân công.
- Cập nhật sửa chữa: dịch vụ, linh kiện thực tế, báo giá và trạng thái.
- Xử lý linh kiện/dịch vụ trong phiếu đổi trả được giao.
- Tra cứu dịch vụ, linh kiện, lịch sử sửa chữa và hồ sơ cá nhân.

Danh sách sidebar phụ thuộc vai trò và quyền riêng tài khoản. Trang cụ thể nhìn thấy có thể khác nếu CCH thay đổi quyền truy cập.

## 5. Luồng nghiệp vụ chính

```mermaid
flowchart TD
    A[TNV chọn/tạo khách hàng và xe] --> B[TNV lập phiếu tiếp nhận]
    B --> C[Phân công một KTV chính]
    C --> D[KTV kiểm tra và lập báo giá]
    D --> E{Khách đồng ý?}
    E -->|Yêu cầu điều chỉnh| F[KTV gửi phiên báo giá mới]
    F --> D
    E -->|Đồng ý| G[KTV xác nhận báo giá]
    G --> H[Đang sửa]
    H --> I{Thiếu linh kiện?}
    I -->|Có| J[Chờ linh kiện]
    J --> K[CCH nhập hàng và xác nhận thực nhận]
    K --> L[KTV ghi nhận linh kiện sử dụng]
    L --> H
    I -->|Không| M[KTV hoàn tất]
    M --> N[TNV lập hóa đơn và thu tiền]
    N --> O[Đã thanh toán]
    O --> P{Có phát sinh đổi trả?}
    P -->|Có| Q[TNV lập phiếu đổi trả]
```

## 6. Khách hàng, xe và tiếp nhận

- Xe được định danh bằng biển số duy nhất và phải gắn chủ xe.
- Hồ sơ khách gồm tên, số điện thoại và các trường thành viên/điểm tích lũy theo schema hiện hành; CCCD nếu nhập phải không trùng.
- TNV tìm hoặc tạo khách/xe trước khi lập phiếu, ghi yêu cầu, hiện trạng và ghi chú tiếp nhận.
- TNV có thể phân công KTV chính khi lập phiếu hoặc xử lý danh sách chưa phân công sau đó.
- Mã phiếu do stored procedure sinh theo ngày/ca. Phiếu mới bắt đầu `CHO_SUA`.
- Dashboard TNV hiển thị chỉ số tiếp nhận, phiếu cần phân công, xe đang sửa và phiếu đổi trả chờ xác nhận; các thao tác nhanh theo vai trò.

## 7. Báo giá và sửa chữa

### Trạng thái phiếu sửa chữa

```mermaid
stateDiagram-v2
    [*] --> CHO_SUA
    CHO_SUA --> CHO_XAC_NHAN: KTV gửi báo giá
    CHO_XAC_NHAN --> CHO_XAC_NHAN: Điều chỉnh/gửi phiên mới
    CHO_XAC_NHAN --> DANG_SUA: KTV xác nhận khách đồng ý
    DANG_SUA --> CHO_LINH_KIEN: Tồn không đủ
    CHO_LINH_KIEN --> DANG_SUA: Nhập đủ, ghi nhận dùng linh kiện
    DANG_SUA --> HOAN_TAT: KTV bấm Hoàn tất
```

- Mỗi phiếu có một KTV chính. Form KTV mở phiếu được điều hướng tới/phiếu đang giao, không tùy ý chọn phiếu của người khác.
- Báo giá có tab dịch vụ và linh kiện đề xuất; báo giá linh kiện không kiểm tồn kho.
- Mỗi lần gửi tạo phiên báo giá với số lần và snapshot tên/đơn vị/đơn giá. Phiên trước bị thay thế khi gửi bản mới; khi `CHO_XAC_NHAN`, KTV có thể nạp bản mới nhất và điều chỉnh lại.
- KTV xác nhận báo giá để chuyển `CHO_XAC_NHAN → DANG_SUA`, đồng thời tự động đồng bộ dịch vụ và linh kiện đủ tồn kho từ báo giá vào danh sách thực tế (nếu thiếu tồn kho sẽ cảnh báo rõ để KTV chuyển `CHO_LINH_KIEN`).
- Trong lúc sửa KTV ghi dịch vụ/linh kiện thực tế. Số lượng và đơn giá thực hiện được lưu theo từng dòng; DB trừ tồn linh kiện khả dụng.
- Nếu thiếu tồn, phiếu có thể chuyển `DANG_SUA → CHO_LINH_KIEN`. Sau khi CCH nhập đủ, KTV ghi nhận dùng linh kiện; DB trừ kho và chuyển lại `DANG_SUA` nguyên tử.
- Chỉ nút Hoàn tất đưa phiếu `DANG_SUA → HOAN_TAT`. Không hoàn tất khi còn chờ linh kiện; phiếu hoàn tất bị khóa chỉnh sửa hạng mục.
- Công việc KTV ưu tiên theo ngày tiếp nhận cũ trước. Dashboard có số phiếu cần hoàn thành, đang sửa, chờ linh kiện và đổi trả cần KTV xử lý.

## 8. Hóa đơn, khuyến mãi, thuế và thanh toán

### Điều kiện và trạng thái

- Chỉ phiếu `HOAN_TAT` lập được hóa đơn; một phiếu tối đa một hóa đơn.
- Trạng thái: `CHUA_THANH_TOAN → DA_THANH_TOAN`. Hóa đơn đã thanh toán không sửa/xóa/quay lại.
- Mã hóa đơn do DB sinh. Danh sách chờ và lịch sử phân trang 10 dòng; bộ lọc ngày trên UI hiện dùng mặc định 7 ngày gần nhất.
- Phương thức `TIEN_MAT` hoặc `CHUYEN_KHOAN`; chuyển khoản không yêu cầu mã giao dịch, QR chứa thông tin người nhận và tổng tiền.

### Tính tiền

```text
Tiền dịch vụ    = Σ(số lượng × đơn giá thực hiện)
Tiền linh kiện  = Σ(số lượng × đơn giá xuất)
Tổng thanh toán = dịch vụ + linh kiện − tiền giảm + thuế
```

| Thành phần hóa đơn | Thuế hiện hành |
|---|---:|
| Chỉ linh kiện | 1,5% tiền linh kiện |
| Chỉ dịch vụ | 7% tiền dịch vụ |
| Có cả hai | 4,5% tổng dịch vụ và linh kiện |

Thuế tính trước khi trừ khuyến mãi. Một hóa đơn áp dụng tối đa một khuyến mãi; không chỉ định mặt hàng thì phạm vi là tất cả mặt hàng đủ điều kiện, có danh sách áp dụng thì chỉ các mã được chỉ định được giảm. Business tính giá trị; DB lưu/kiểm tra trạng thái thanh toán.

## 9. Đổi trả, hoàn tiền, đổi mới và sửa lại miễn phí

### Điều kiện lập phiếu

- Hóa đơn đã thanh toán, trong hạn 7 ngày, có lý do và ít nhất một dòng hạng mục.
- Tổng số lượng đổi trả không vượt số trên hóa đơn sau khi trừ các phiếu đã lập trước.
- TNV lập phiếu, chọn hướng theo từng dòng: `HOAN_TIEN`, `DOI_MOI` hoặc `SUA_LAI_MIEN_PHI`.
- Đổi mới chỉ áp dụng linh kiện; sửa lại miễn phí chỉ áp dụng dịch vụ. Chính sách đổi khác mã linh kiện chưa nằm trong phạm vi hiện tại.

### Hoàn tiền

1. Lập phiếu chỉ ghi số tiền dự kiến phải hoàn; chưa làm giảm doanh thu và không đổi tồn kho.
2. TNV thực trả tiền cho khách rồi bấm xác nhận, chọn phương thức ngay cạnh nút.
3. Chuyển khoản bắt buộc mã giao dịch. Hệ thống lưu `DA_HOAN_TIEN`, phương thức, thời điểm, nhân viên và mã giao dịch.
4. Doanh thu giảm theo ngày hoàn thực tế, không theo ngày lập phiếu. Không có bước/trạng thái đối soát riêng.

Trạng thái hoàn tiền: `CHO_HOAN_TIEN`, `DA_HOAN_TIEN`, `KHONG_CAN_HOAN_TIEN`.

### Đổi mới linh kiện

```mermaid
sequenceDiagram
    actor TNV as Tiếp nhận viên
    actor KTV as Kỹ thuật viên phụ trách
    participant DB as SQL Server
    TNV->>DB: Lập phiếu: mã linh kiện, SL đổi, SL khách giao lại
    Note over DB: Chưa nhập tồn, chưa cấp linh kiện mới
    KTV->>DB: Phân loại linh kiện cũ theo dòng
    Note over DB: Tồn khả dụng hoặc tồn linh kiện lỗi
    KTV->>DB: Cấp linh kiện mới cùng mã
    Note over DB: Kiểm tra và trừ tồn khả dụng
    KTV->>DB: Ghi nhận lắp đặt và kết quả kiểm tra
    DB-->>KTV: Đủ điều kiện thì chờ TNV bàn giao
    TNV->>DB: Xác nhận bàn giao khách
    DB-->>TNV: Ghi người/giờ bàn giao, hoàn tất phiếu
```

- SL khách giao lại phải bằng SL đổi mới. KTV được giao phiếu phân loại linh kiện thu hồi thành tồn khả dụng hoặc tồn lỗi; hàng lỗi không thể xuất dùng.
- Phải phân loại đủ trước khi cấp mới. DB trừ tồn khả dụng lúc cấp; không tự coi hàng khách trả là hàng dùng lại.
- KTV ghi nhận lắp và kiểm tra `DAT`/`CHUA_DAT`; chỉ khi tất cả dòng đổi mới đạt mới đủ điều kiện bàn giao.
- TNV xác nhận bàn giao; lưu nhân viên, thời điểm và trạng thái hoàn tất.

### Sửa lại dịch vụ miễn phí

- KTV phụ trách ghi nhận dịch vụ đã sửa lại; không hoàn tiền và không đổi tồn kho.
- Phiếu chỉ chờ bàn giao khi mọi dòng sửa lại xong và mọi dòng đổi mới linh kiện (nếu có) kiểm tra đạt.
- TNV xác nhận bàn giao để hoàn tất phiếu.

### Trạng thái xử lý đổi mới

`KHONG_AP_DUNG → CHO_KY_THUAT → DANG_XU_LY → CHO_BAN_GIAO → HOAN_TAT`.

Lịch sử phân loại linh kiện cũ, cấp mới, lắp/kiểm tra và sửa lại miễn phí dùng chung bảng `XuLyLinhKienDoiTra`; `loaiThaoTac` phân biệt từng nghiệp vụ. Chỉ sự kiện phân loại được tính vào số lượng đã phân loại.

## 10. Tồn kho và nhập hàng

- **Tồn khả dụng** dùng để xuất cho sửa chữa và kiểm tra cảnh báo.
- **Tồn linh kiện lỗi** ghi riêng; không cộng vào khả năng xuất và không thay thế tồn khả dụng.
- Hoàn tiền tự nó không tác động tồn. KTV phân loại hàng khách giao lại theo một trong hai hướng đã chốt.
- Cảnh báo khi tồn khả dụng dưới 5; 1–4 sắp hết, 0 hết hàng.
- Chỉ CCH tạo/gửi email đặt hàng cho nhà cung cấp, không phải KTV. Có thể chọn email gần đây.
- Yêu cầu được lưu trước khi gửi để gửi lại khi SMTP lỗi; mỗi linh kiện tối đa một yêu cầu đang chờ. Chỉ email gửi thành công mới cho phép xác nhận nhập.
- CCH nhập số **thực nhận** (có thể khác số đặt). Trigger DB cộng đúng số thực nhận một lần; Java không cộng tồn lần thứ hai.
- Trang cảnh báo chỉ tải dữ liệu sau thao tác tìm kiếm.

## 11. Dashboard, báo cáo và tra cứu

### Dashboard

- **TNV:** tiếp nhận hôm nay, phiếu chưa phân KTV, xe đang sửa, phiếu đổi trả chờ TNV xác nhận; lối tắt tiếp nhận, thu tiền và đổi trả.
- **KTV:** phiếu cần hoàn thành, đang sửa, chờ linh kiện, phiếu đổi trả chờ kỹ thuật; danh sách công việc gần đây ưu tiên phiếu cũ.
- **CCH:** hoạt động kho, doanh thu và các chức năng quản trị/báo cáo theo menu.
- Màn hình có cơ chế tải lại chỉ số sau nghiệp vụ thay đổi trạng thái tương ứng.

### Báo cáo và tra cứu

- Thống kê tiếp nhận theo phiếu/trạng thái/nhân viên và thời gian.
- Thống kê sửa chữa theo KTV, dịch vụ/linh kiện, trạng thái và ngày.
- Báo cáo doanh thu, khuyến mãi, thuế và hoàn tiền theo thời điểm nghiệp vụ.
- Business tính thuế, giảm giá, tổng hoàn và KPI; DB thực hiện các phép tổng hợp `SUM/COUNT/GROUP BY` trên dữ liệu đã lưu khi phù hợp.
- Tra cứu tab phân theo vai trò: CCH (dịch vụ, linh kiện, khách, lịch sử sửa chữa/tiếp nhận); TNV (dịch vụ, khách, lịch sử tiếp nhận); KTV (dịch vụ, linh kiện, lịch sử sửa chữa).
- Một số danh sách để trống khi mới mở và chỉ truy vấn khi người dùng nhập tiêu chí/bấm Tìm kiếm.

## 12. Bảo mật và an toàn dữ liệu

### Đăng nhập, quyền và dữ liệu nhạy cảm

- Tài khoản liên kết với hồ sơ nhân viên; mật khẩu băm SHA-256 hex in hoa theo quy ước repository.
- Quyền màn hình kiểm tra ở MainFrame/session và quyền nghiệp vụ kiểm tra tại Business; DB vẫn bảo vệ các luật dữ liệu quan trọng.
- OTP khôi phục mật khẩu và cảnh báo gửi ngoài phụ thuộc cấu hình ứng dụng/runtime.

### Giám sát và PIN cấp hai

- JDBC proxy audit giám sát câu lệnh ghi. Các tình huống như xóa hàng loạt/không điều kiện, DDL phá hủy, sửa dữ liệu cốt lõi vào khung 00:00–05:00 và thao tác có nguy cơ xóa CCH có thể bị chặn.
- Hành vi nhạy cảm bị chặn yêu cầu PIN cấp hai; đúng PIN cấp quyền ngoại lệ tạm thời. Sai quá ngưỡng có thể khóa phiên, hủy giao dịch, kích hoạt sao lưu log khẩn cấp và gửi cảnh báo tùy cấu hình.

### Sao lưu/phục hồi

- Chỉ máy trạm CCH chạy scheduler và sao lưu cuối ca; TNV/KTV thoát mà không khởi chạy backup.
- Hỗ trợ FULL/DIFF/LOG. Chuỗi phục hồi: FULL gốc `WITH REPLACE, NORECOVERY` → bản trung gian `NORECOVERY` không `REPLACE` → bản đích `RECOVERY`.
- Khóa ứng dụng phân tán ngăn hai máy trạm sao lưu đồng thời.
- Vận hành cần đúng quyền SQL Server, nơi lưu bản backup, scheduler và cấu hình runtime; tài liệu này không chứa bí mật cấu hình.

## 13. Nhóm dữ liệu chính

| Nhóm | Bảng/entity tiêu biểu | Nội dung |
|---|---|---|
| Tài khoản/quyền | `NhanVien`, `TaiKhoan`, quyền chức năng/tài khoản | Hồ sơ, đăng nhập, RBAC |
| Khách và xe | `KhachHang`, `Xe` | Liên hệ, biển số, thông số, chủ xe |
| Sửa chữa | `PhieuTiepNhanSuaChua`, `ChiTietDichVu`, `ChiTietLinhKien` | Yêu cầu, KTV, trạng thái, công việc thực tế |
| Báo giá | `BaoGiaSuaChua`, `ChiTietBaoGia` | Phiên, thứ tự phiên, snapshot và quyết định |
| Hóa đơn | `HoaDon` và quan hệ chi tiết | Tổng tiền, thuế/giảm, trạng thái và thanh toán |
| Đổi trả | `PhieuDoiTra`, `ChiTietDoiTra`, `XuLyLinhKienDoiTra` | Hoàn, đổi mới, phân loại hàng cũ, lắp/kiểm tra/sửa lại |
| Kho/nhập | `LinhKien`, `YeuCauNhapHang` | Tồn khả dụng/lỗi, yêu cầu và thực nhận |
| Khuyến mãi | `KhuyenMai`, `KhuyenMai_DichVu`, `KhuyenMai_LinhKien` | Hiệu lực và phạm vi mặt hàng |
| Báo cáo | View tổng hợp | Lịch sử, số tiền và doanh thu đã lưu |

Tên/chi tiết cột chính xác theo migration đang áp dụng. Tránh cập nhật tay các cột trạng thái, tồn hoặc tiền ngoài nghiệp vụ có kiểm soát.

## 14. Quy tắc mã

| Đối tượng | Định dạng |
|---|---|
| Phiếu sửa chữa | `PSC` + ngày `ddMMyyyy` + ca `A/P` + số thứ tự |
| Hóa đơn | `HD` + ngày `ddMMyyyy` + ca `A/P` + số thứ tự |
| Phiếu đổi trả | `PDT` + ngày `ddMMyyyy` + ca `A/P` + số thứ tự |
| Khách hàng | `KH` + 6 chữ số |
| Dịch vụ/linh kiện | `DV`/`LK` + tối thiểu 5 chữ số |
| Nhân viên/đăng nhập | `CCH`/`TNV`/`KTV` + 3 chữ số |

Mã do DB/stored procedure sinh, không tự đoán số tiếp theo từ giao diện.

## 15. Phím tắt UI

| Phím | Tác dụng chung |
|---|---|
| `Ctrl + F` | Focus ô tìm kiếm phù hợp |
| `Enter` ở ô tìm kiếm | Chạy lọc, rồi chuyển focus tới danh sách ở màn hình đã hỗ trợ |
| `Enter` ở bảng | Mở chi tiết dòng chọn nếu có; danh sách chờ thanh toán mở quy trình hóa đơn, không tự trả tiền |
| `F2` | Tạo mới ở trang hỗ trợ, trừ màn hình có hành động nghiệp vụ riêng |
| `F3` | Sửa dòng chọn ở trang hỗ trợ |
| `F5` | Làm mới |
| `Ctrl + Enter` | Lưu/xác nhận một số thao tác an toàn; không tự thanh toán/hoàn tiền |
| `Esc` | Đóng/hủy một số hộp thoại |
| `F1` | Mở Trợ giúp |

Dashboard TNV hiện giữ phím nghiệp vụ F2 tiếp nhận, F3 thu tiền, F4 đổi trả, F5 làm mới. Enter trong bảng chỉ mở chi tiết khi trang đã nối hành động phù hợp.

## 16. Trạng thái và tính bất biến

- Phiếu sửa chữa: `CHO_SUA`, `CHO_XAC_NHAN`, `DANG_SUA`, `CHO_LINH_KIEN`, `HOAN_TAT`; hoàn tất là cuối và khóa nội dung.
- Hóa đơn: `CHUA_THANH_TOAN`, `DA_THANH_TOAN`; thanh toán là một chiều.
- Phiếu đổi trả tách trạng thái hoàn tiền và trạng thái đổi mới/kỹ thuật. Một phiếu có thể chứa nhiều hướng xử lý theo từng dòng.
- Tồn chỉ đổi khi DB ghi nhận thao tác hợp lệ; không được suy luận đã nhập kho chỉ vì có phiếu hoàn tiền.
- Thời điểm báo cáo phải theo đúng sự kiện: doanh thu hoàn trừ ở ngày hoàn thực tế.

## 17. Chạy môi trường phát triển

```powershell
docker compose -f infra/docker/compose.yml up -d
mvn -q compile
```

- Công nghệ: Java 17, Swing, FlatLaf, JDBC thuần, SQL Server 2022.
- Cấu hình JDBC đọc từ `infra/docker/.env` qua `DatabaseConfig`; không sao chép giá trị cấu hình bí mật vào tài liệu.
- Flyway chạy trong container theo thiết lập dự án; Java không tự migrate DB.
- Seed demo nằm ở `infra/database/seed/CarZone_Demo.sql`, không thay thế migration.
- Repository hiện có migration tới V21. DB cụ thể đã áp dụng tới phiên bản nào phải kiểm tra riêng; có mã nguồn migration không đồng nghĩa DB đích đã chạy migration.

## 18. Phạm vi chưa nên suy diễn

1. **Đổi linh kiện khác mã:** chưa hỗ trợ; hiện yêu cầu cùng mã linh kiện.
2. **Cấu hình vận hành:** SMTP, OTP, PIN, backup, quyền máy chủ cần kiểm chứng trên runtime; biên dịch không xác nhận chúng hoạt động.
3. **Phiên bản DB:** xác minh Flyway history trước khi chạy màn hình dùng cột/procedure mới.
4. **Bảo hành:** chức năng và giới hạn cụ thể phụ thuộc luồng/điều kiện đang có trong code và DB; tên menu “đổi trả/bảo hành” không tự hàm ý mọi quy trình bảo hành nhà sản xuất đã được triển khai.
5. **Tài liệu Word cũ:** một số nội dung có thể lệch công thức thuế/khuyến mãi và quy tắc mới. Với quyết định gần đây, đối chiếu mã nguồn, migration mới và `ai-context/business-rules.md`; nếu chúng còn mâu thuẫn thì hỏi chủ dự án.

## 19. Tài liệu liên quan

- [Luật nghiệp vụ](../ai-context/business-rules.md)
- [Quyết định đã chốt](../ai-context/decisions.md)
- [Tiến độ chức năng](../ai-context/PROGRESS.md)
- [Flyway migrations](../infra/database/fly_way_migrations/)
- [Cấu hình Maven](../pom.xml)
- [Entry point](../src/app/App.java)

---

**Tóm tắt:** TNV tiếp nhận và thu tiền; KTV báo giá, sửa xe và xử lý kỹ thuật đổi trả; CCH quản trị danh mục, kho, báo cáo và an toàn dữ liệu. UI → Business → DAO → SQL Server phối hợp để mọi thay đổi quyền, trạng thái, tiền và tồn kho được kiểm tra, ghi nhận nhất quán.
